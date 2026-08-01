package com.aiquiz.service.impl;

import com.aiquiz.dto.PracticeSubmitDTO;
import com.aiquiz.entity.*;
import com.aiquiz.mapper.*;
import com.aiquiz.service.AiService;
import com.aiquiz.service.StudentProfileService;
import com.aiquiz.vo.StudentProfileVO;
import com.aiquiz.vo.WrongAnswerStatVO;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StudentProfileServiceImpl implements StudentProfileService {

    private final AnswerRecordMapper answerRecordMapper;
    private final HomeworkAnswerMapper homeworkAnswerMapper;
    private final HomeworkRecordMapper homeworkRecordMapper;
    private final ExamRecordMapper examRecordMapper;
    private final QuestionMapper questionMapper;
    private final UserMapper userMapper;
    private final ClassStudentMapper classStudentMapper;
    private final KnowledgePointMapper knowledgePointMapper;
    private final AiService aiService;

    public StudentProfileServiceImpl(AnswerRecordMapper answerRecordMapper,
                                      HomeworkAnswerMapper homeworkAnswerMapper,
                                      HomeworkRecordMapper homeworkRecordMapper,
                                      ExamRecordMapper examRecordMapper,
                                      QuestionMapper questionMapper,
                                      UserMapper userMapper,
                                      ClassStudentMapper classStudentMapper,
                                      KnowledgePointMapper knowledgePointMapper,
                                      AiService aiService) {
        this.answerRecordMapper = answerRecordMapper;
        this.homeworkAnswerMapper = homeworkAnswerMapper;
        this.homeworkRecordMapper = homeworkRecordMapper;
        this.examRecordMapper = examRecordMapper;
        this.questionMapper = questionMapper;
        this.userMapper = userMapper;
        this.classStudentMapper = classStudentMapper;
        this.knowledgePointMapper = knowledgePointMapper;
        this.aiService = aiService;
    }

    @Override
    public StudentProfileVO getMyProfile(Long studentId) {
        return getStudentProfile(studentId);
    }

    @Override
    public StudentProfileVO getStudentProfile(Long studentId) {
        User user = userMapper.findById(studentId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Map<String, int[]> kpMap = new LinkedHashMap<>();

        // Collect from exam answer records
        List<ExamRecord> examRecords = examRecordMapper.findByUserId(studentId, 0, 1000);
        for (ExamRecord er : examRecords) {
            List<AnswerRecord> arList = answerRecordMapper.findByRecordId(er.getId());
            for (AnswerRecord ar : arList) {
                extractKnowledgePoint(ar.getAiAnalysis(), ar.getIsCorrect(), kpMap);
            }
        }

        // Collect from homework answers
        List<HomeworkRecord> hwRecords = homeworkRecordMapper.findByStudentId(studentId, 0, 1000);
        for (HomeworkRecord hr : hwRecords) {
            List<HomeworkAnswer> haList = homeworkAnswerMapper.findByRecordId(hr.getId());
            for (HomeworkAnswer ha : haList) {
                extractKnowledgePoint(ha.getAiAnalysis(), ha.getIsCorrect(), kpMap);
            }
        }

        // Also load from knowledge_point cache
        List<KnowledgePoint> cached = knowledgePointMapper.findByStudentId(studentId);
        for (KnowledgePoint kp : cached) {
            int[] counts = kpMap.getOrDefault(kp.getPointName(), new int[]{0, 0});
            counts[0] += kp.getTotalCount();
            counts[1] += kp.getCorrectCount();
            kpMap.put(kp.getPointName(), counts);
        }

        List<StudentProfileVO.KnowledgePointItem> items = new ArrayList<>();
        int totalQ = 0, correctQ = 0;

        for (Map.Entry<String, int[]> entry : kpMap.entrySet()) {
            int[] counts = entry.getValue();
            totalQ += counts[0];
            correctQ += counts[1];

            StudentProfileVO.KnowledgePointItem item = new StudentProfileVO.KnowledgePointItem();
            item.setPointName(entry.getKey());
            item.setTotalCount(counts[0]);
            item.setCorrectCount(counts[1]);
            item.setMasteryRate(counts[0] > 0 ? (double) counts[1] / counts[0] * 100 : 0);
            items.add(item);
        }

        items.sort((a, b) -> a.getMasteryRate().compareTo(b.getMasteryRate()));

        StudentProfileVO vo = new StudentProfileVO();
        vo.setStudentId(studentId);
        vo.setStudentName(user.getNickname() != null ? user.getNickname() : user.getUsername());
        vo.setTotalQuestions(totalQ);
        vo.setCorrectQuestions(correctQ);

        // Compute avg score across all submissions
        BigDecimal totalScore = BigDecimal.ZERO;
        int totalSubmissions = 0;
        for (ExamRecord er : examRecords) {
            if (er.getScore() != null) {
                totalScore = totalScore.add(er.getScore());
                totalSubmissions++;
            }
        }
        for (HomeworkRecord hr : hwRecords) {
            if (hr.getScore() != null) {
                totalScore = totalScore.add(hr.getScore());
                totalSubmissions++;
            }
        }
        vo.setAvgScore(totalSubmissions > 0
                ? totalScore.divide(BigDecimal.valueOf(totalSubmissions), 1, RoundingMode.HALF_UP)
                : BigDecimal.ZERO);
        vo.setKnowledgePoints(items);

        return vo;
    }

    private void extractKnowledgePoint(String aiAnalysis, Integer isCorrect, Map<String, int[]> kpMap) {
        if (aiAnalysis == null || aiAnalysis.isEmpty()) return;
        try {
            JSONObject ai = JSON.parseObject(aiAnalysis);
            String kp = ai.getString("knowledgePoint");
            if (kp == null || kp.isEmpty()) return;
            int[] counts = kpMap.getOrDefault(kp, new int[]{0, 0});
            counts[0]++;
            if (isCorrect != null && isCorrect == 1) {
                counts[1]++;
            }
            kpMap.put(kp, counts);
        } catch (Exception ignored) {}
    }

    @Override
    public List<Question> getWeakQuestions(Long studentId) {
        StudentProfileVO profile = getStudentProfile(studentId);
        List<String> weakPoints = profile.getKnowledgePoints().stream()
                .filter(kp -> kp.getMasteryRate() < 60 && kp.getTotalCount() >= 2)
                .map(StudentProfileVO.KnowledgePointItem::getPointName)
                .collect(Collectors.toList());

        if (weakPoints.isEmpty()) {
            weakPoints = profile.getKnowledgePoints().stream()
                    .sorted(Comparator.comparing(StudentProfileVO.KnowledgePointItem::getMasteryRate))
                    .limit(3)
                    .map(StudentProfileVO.KnowledgePointItem::getPointName)
                    .collect(Collectors.toList());
        }

        List<Question> result = new ArrayList<>();
        for (String kp : weakPoints) {
            List<Question> qs = questionMapper.findByPage(null, null, null, kp, 0, 5);
            result.addAll(qs);
        }

        if (result.isEmpty()) {
            // Fallback: get random questions
            result = questionMapper.findByPage(null, null, null, null, 0, 10);
        }

        return result.stream().distinct().limit(10).collect(Collectors.toList());
    }

    @Override
    public StudentProfileVO submitPractice(Long studentId, PracticeSubmitDTO dto) {
        for (PracticeSubmitDTO.AnswerItem item : dto.getAnswers()) {
            Question q = questionMapper.findById(item.getQuestionId());
            if (q == null) continue;

            boolean correct = false;
            String knowledgePoint = null;

            if ("SHORT_ANSWER".equals(q.getType())) {
                try {
                    String aiResponse = aiService.gradeShortAnswer(q.getContent(), q.getAnswer(), item.getUserAnswer());
                    String jsonStr = cleanJson(aiResponse);
                    JSONObject aiResult = JSON.parseObject(jsonStr);
                    double pct = aiResult.getIntValue("score") / 100.0;
                    correct = pct >= 0.6;
                    knowledgePoint = aiResult.getString("summary");
                } catch (Exception ignored) {}
            } else {
                correct = isAnswerCorrect(q, item.getUserAnswer());
                // Try to get knowledge point from analysis
                if (q.getAnalysis() != null && !q.getAnalysis().isEmpty()) {
                    knowledgePoint = q.getSubject();
                }
            }

            // Update knowledge_point table
            if (knowledgePoint != null && !knowledgePoint.isEmpty()) {
                KnowledgePoint kp = new KnowledgePoint();
                kp.setStudentId(studentId);
                kp.setPointName(knowledgePoint.length() > 100 ? knowledgePoint.substring(0, 100) : knowledgePoint);
                kp.setTotalCount(1);
                kp.setCorrectCount(correct ? 1 : 0);
                try {
                    knowledgePointMapper.upsert(kp);
                } catch (Exception ignored) {}
            }
        }

        return getStudentProfile(studentId);
    }

    @Override
    public List<WrongAnswerStatVO> getExamWrongStats(Long examId) {
        List<ExamRecord> records = examRecordMapper.findByExamId(examId);
        Map<Long, Integer> wrongCount = new HashMap<>();
        Map<Long, Integer> totalCount = new HashMap<>();

        for (ExamRecord record : records) {
            List<AnswerRecord> arList = answerRecordMapper.findByRecordId(record.getId());
            for (AnswerRecord ar : arList) {
                totalCount.merge(ar.getQuestionId(), 1, Integer::sum);
                if (ar.getIsCorrect() != null && ar.getIsCorrect() == 0) {
                    wrongCount.merge(ar.getQuestionId(), 1, Integer::sum);
                }
            }
        }

        List<WrongAnswerStatVO> result = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : totalCount.entrySet()) {
            Long qid = entry.getKey();
            int total = entry.getValue();
            int wrong = wrongCount.getOrDefault(qid, 0);
            Question q = questionMapper.findById(qid);
            if (q == null) continue;

            WrongAnswerStatVO vo = new WrongAnswerStatVO();
            vo.setQuestionId(qid);
            vo.setContent(q.getContent().length() > 50 ? q.getContent().substring(0, 50) + "..." : q.getContent());
            vo.setType(q.getType());
            vo.setAnswer(q.getAnswer());
            vo.setWrongCount(wrong);
            vo.setTotalCount(total);
            vo.setWrongRate(total > 0 ? (double) wrong / total * 100 : 0);
            result.add(vo);
        }

        result.sort((a, b) -> b.getWrongRate().compareTo(a.getWrongRate()));
        return result;
    }

    @Override
    public List<StudentProfileVO> getClassStudentProfiles(Long classId) {
        List<ClassStudent> csList = classStudentMapper.findByClassId(classId);
        return csList.stream()
                .map(cs -> getStudentProfile(cs.getStudentId()))
                .collect(Collectors.toList());
    }

    private boolean isAnswerCorrect(Question question, String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) return false;
        String correct = question.getAnswer().trim().replaceAll("\\s+", "").toUpperCase();
        String user = userAnswer.trim().replaceAll("\\s+", "").toUpperCase();
        if ("MULTI_CHOICE".equals(question.getType())) {
            Set<String> correctSet = new TreeSet<>(Arrays.asList(correct.split(",")));
            Set<String> userSet = new TreeSet<>(Arrays.asList(user.split(",")));
            return correctSet.equals(userSet);
        }
        return correct.equals(user);
    }

    private String cleanJson(String raw) {
        String s = raw.trim();
        if (s.startsWith("```")) {
            s = s.replaceAll("```json?", "").replaceAll("```", "").trim();
        }
        int start = s.indexOf('{');
        int end = s.lastIndexOf('}');
        if (start >= 0 && end > start) {
            s = s.substring(start, end + 1);
        }
        return s;
    }
}
