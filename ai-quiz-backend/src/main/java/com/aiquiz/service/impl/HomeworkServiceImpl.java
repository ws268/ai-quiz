package com.aiquiz.service.impl;

import com.aiquiz.common.PageResult;
import com.aiquiz.dto.HomeworkDTO;
import com.aiquiz.dto.SubmitHomeworkDTO;
import com.aiquiz.entity.*;
import com.aiquiz.mapper.*;
import com.aiquiz.service.AiService;
import com.aiquiz.service.HomeworkService;
import com.aiquiz.vo.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HomeworkServiceImpl implements HomeworkService {

    private final HomeworkMapper homeworkMapper;
    private final HomeworkQuestionMapper homeworkQuestionMapper;
    private final HomeworkRecordMapper homeworkRecordMapper;
    private final HomeworkAnswerMapper homeworkAnswerMapper;
    private final QuestionMapper questionMapper;
    private final ClassInfoMapper classInfoMapper;
    private final ClassStudentMapper classStudentMapper;
    private final UserMapper userMapper;
    private final KnowledgePointMapper knowledgePointMapper;
    private final AiService aiService;

    public HomeworkServiceImpl(HomeworkMapper homeworkMapper, HomeworkQuestionMapper homeworkQuestionMapper,
                                HomeworkRecordMapper homeworkRecordMapper, HomeworkAnswerMapper homeworkAnswerMapper,
                                QuestionMapper questionMapper, ClassInfoMapper classInfoMapper,
                                ClassStudentMapper classStudentMapper, UserMapper userMapper,
                                KnowledgePointMapper knowledgePointMapper, AiService aiService) {
        this.homeworkMapper = homeworkMapper;
        this.homeworkQuestionMapper = homeworkQuestionMapper;
        this.homeworkRecordMapper = homeworkRecordMapper;
        this.homeworkAnswerMapper = homeworkAnswerMapper;
        this.questionMapper = questionMapper;
        this.classInfoMapper = classInfoMapper;
        this.classStudentMapper = classStudentMapper;
        this.userMapper = userMapper;
        this.knowledgePointMapper = knowledgePointMapper;
        this.aiService = aiService;
    }

    @Override
    @Transactional
    public HomeworkDetailVO createHomework(HomeworkDTO dto, Long teacherId) {
        ClassInfo ci = classInfoMapper.findById(dto.getClassId());
        if (ci == null || !ci.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("无权在此班级创建作业");
        }

        Homework homework = new Homework();
        homework.setClassId(dto.getClassId());
        homework.setTitle(dto.getTitle());
        homework.setSubject(dto.getSubject());
        homework.setDeadline(dto.getDeadline());
        homework.setCreatedBy(teacherId);
        homeworkMapper.insert(homework);

        List<HomeworkQuestion> hqList = new ArrayList<>();
        for (int i = 0; i < dto.getQuestions().size(); i++) {
            HomeworkDTO.HomeworkQuestionItem item = dto.getQuestions().get(i);
            HomeworkQuestion hq = new HomeworkQuestion();
            hq.setHomeworkId(homework.getId());
            hq.setQuestionId(item.getQuestionId());
            hq.setScore(item.getScore() != null ? item.getScore() : 5);
            hq.setSortOrder(item.getSortOrder() != null ? item.getSortOrder() : i);
            hqList.add(hq);
        }

        if (!hqList.isEmpty()) {
            homeworkQuestionMapper.batchInsert(hqList);
        }

        return getHomeworkDetail(homework.getId());
    }

    @Override
    @Transactional
    public HomeworkDetailVO updateHomework(HomeworkDTO dto, Long teacherId) {
        Homework homework = homeworkMapper.findById(dto.getId());
        if (homework == null || !homework.getCreatedBy().equals(teacherId)) {
            throw new RuntimeException("无权编辑此作业");
        }

        homework.setTitle(dto.getTitle());
        homework.setSubject(dto.getSubject());
        homework.setDeadline(dto.getDeadline());
        homeworkMapper.update(homework);

        homeworkQuestionMapper.deleteByHomeworkId(dto.getId());

        List<HomeworkQuestion> hqList = new ArrayList<>();
        for (int i = 0; i < dto.getQuestions().size(); i++) {
            HomeworkDTO.HomeworkQuestionItem item = dto.getQuestions().get(i);
            HomeworkQuestion hq = new HomeworkQuestion();
            hq.setHomeworkId(dto.getId());
            hq.setQuestionId(item.getQuestionId());
            hq.setScore(item.getScore() != null ? item.getScore() : 5);
            hq.setSortOrder(item.getSortOrder() != null ? item.getSortOrder() : i);
            hqList.add(hq);
        }

        if (!hqList.isEmpty()) {
            homeworkQuestionMapper.batchInsert(hqList);
        }

        return getHomeworkDetail(dto.getId());
    }

    @Override
    @Transactional
    public void deleteHomework(Long homeworkId, Long teacherId) {
        Homework homework = homeworkMapper.findById(homeworkId);
        if (homework == null || !homework.getCreatedBy().equals(teacherId)) {
            throw new RuntimeException("无权删除此作业");
        }
        List<HomeworkRecord> records = homeworkRecordMapper.findByHomeworkId(homeworkId);
        for (HomeworkRecord record : records) {
            homeworkAnswerMapper.deleteByRecordId(record.getId());
        }
        homeworkRecordMapper.deleteByHomeworkId(homeworkId);
        homeworkQuestionMapper.deleteByHomeworkId(homeworkId);
        homeworkMapper.deleteById(homeworkId);
    }

    @Override
    public PageResult<HomeworkVO> getHomeworkList(Long classId, int page, int size) {
        int offset = (page - 1) * size;
        List<Homework> list = homeworkMapper.findByClassId(classId, offset, size);
        long total = homeworkMapper.countByClassId(classId);

        List<HomeworkVO> vos = list.stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(vos, total, size, page);
    }

    @Override
    public HomeworkDetailVO getHomeworkDetail(Long homeworkId) {
        Homework homework = homeworkMapper.findById(homeworkId);
        if (homework == null) {
            throw new RuntimeException("作业不存在");
        }
        return toDetailVO(homework, true);
    }

    @Override
    public HomeworkDetailVO getHomeworkForTaking(Long homeworkId) {
        Homework homework = homeworkMapper.findById(homeworkId);
        if (homework == null) {
            throw new RuntimeException("作业不存在");
        }
        return toDetailVO(homework, false);
    }

    @Override
    public Object startHomework(Long homeworkId, Long studentId) {
        Homework homework = homeworkMapper.findById(homeworkId);
        if (homework == null) {
            throw new RuntimeException("作业不存在");
        }

        HomeworkRecord existing = homeworkRecordMapper.findByHomeworkAndStudent(homeworkId, studentId);
        if (existing != null) {
            if ("SUBMITTED".equals(existing.getStatus())) {
                throw new RuntimeException("已提交过该作业");
            }
            return existing;
        }

        HomeworkRecord record = new HomeworkRecord();
        record.setHomeworkId(homeworkId);
        record.setStudentId(studentId);
        record.setStatus("IN_PROGRESS");
        record.setStartTime(new Date());
        homeworkRecordMapper.insert(record);
        return record;
    }

    @Override
    @Transactional
    public HomeworkResultVO submitHomework(Long recordId, SubmitHomeworkDTO dto, Long studentId) {
        HomeworkRecord record = homeworkRecordMapper.findById(recordId);
        if (record == null || !record.getStudentId().equals(studentId)) {
            throw new RuntimeException("作业记录不存在");
        }
        if ("SUBMITTED".equals(record.getStatus())) {
            throw new RuntimeException("已提交过作业");
        }

        List<HomeworkQuestion> hqList = homeworkQuestionMapper.findByHomeworkId(record.getHomeworkId());
        Map<Long, HomeworkQuestion> hqMap = hqList.stream()
                .collect(Collectors.toMap(HomeworkQuestion::getQuestionId, e -> e));

        int totalScoreVal = hqList.stream().mapToInt(HomeworkQuestion::getScore).sum();

        List<HomeworkAnswer> answers = new ArrayList<>();
        BigDecimal totalScore = BigDecimal.ZERO;

        for (SubmitHomeworkDTO.AnswerItem item : dto.getAnswers()) {
            Question question = questionMapper.findById(item.getQuestionId());
            if (question == null) continue;

            HomeworkQuestion hq = hqMap.get(item.getQuestionId());
            if (hq == null) continue;

            HomeworkAnswer ha = new HomeworkAnswer();
            ha.setRecordId(recordId);
            ha.setQuestionId(item.getQuestionId());
            ha.setUserAnswer(item.getUserAnswer());

            if ("SHORT_ANSWER".equals(question.getType())) {
                try {
                    String aiResponse = aiService.gradeShortAnswer(question.getContent(), question.getAnswer(), item.getUserAnswer());
                    String jsonStr = aiResponse.trim();
                    if (jsonStr.startsWith("```")) {
                        jsonStr = jsonStr.replaceAll("```json?", "").replaceAll("```", "").trim();
                    }
                    int s = jsonStr.indexOf('{');
                    int e = jsonStr.lastIndexOf('}');
                    if (s >= 0 && e > s) {
                        jsonStr = jsonStr.substring(s, e + 1);
                    }
                    JSONObject aiResult = JSON.parseObject(jsonStr);
                    double pct = aiResult.getIntValue("score") / 100.0;
                    BigDecimal score = BigDecimal.valueOf(pct).multiply(BigDecimal.valueOf(hq.getScore()));
                    ha.setScore(score);
                    ha.setIsCorrect(pct >= 0.6 ? 1 : 0);
                    ha.setAiAnalysis(jsonStr);
                    totalScore = totalScore.add(score);
                } catch (Exception ex) {
                    ha.setScore(BigDecimal.ZERO);
                    ha.setIsCorrect(0);
                }
            } else {
                boolean correct = isAnswerCorrect(question, item.getUserAnswer());
                ha.setIsCorrect(correct ? 1 : 0);
                BigDecimal score = correct ? BigDecimal.valueOf(hq.getScore()) : BigDecimal.ZERO;
                ha.setScore(score);
                totalScore = totalScore.add(score);

                if (!correct && item.getUserAnswer() != null && !item.getUserAnswer().trim().isEmpty()) {
                    try {
                        String aiAnalysis = aiService.analyzeWrongAnswer(
                                question.getContent(), question.getOptionsJson(),
                                question.getAnswer(), item.getUserAnswer());
                        String jsonStr = aiAnalysis.trim();
                        if (jsonStr.startsWith("```")) {
                            jsonStr = jsonStr.replaceAll("```json?", "").replaceAll("```", "").trim();
                        }
                        int s = jsonStr.indexOf('{');
                        int e = jsonStr.lastIndexOf('}');
                        if (s >= 0 && e > s) {
                            jsonStr = jsonStr.substring(s, e + 1);
                        }
                        ha.setAiAnalysis(jsonStr);
                    } catch (Exception ignored) {}
                }
            }
            answers.add(ha);
        }

        if (!answers.isEmpty()) {
            homeworkAnswerMapper.batchInsert(answers);
        }

        record.setScore(totalScore);
        record.setSubmitTime(new Date());
        record.setStatus("SUBMITTED");
        homeworkRecordMapper.update(record);

        // Update knowledge points
        updateKnowledgePoints(studentId, answers);

        return getHomeworkResult(recordId, studentId);
    }

    private void updateKnowledgePoints(Long studentId, List<HomeworkAnswer> answers) {
        for (HomeworkAnswer ha : answers) {
            if (ha.getAiAnalysis() == null || ha.getAiAnalysis().isEmpty()) continue;
            try {
                JSONObject ai = JSON.parseObject(ha.getAiAnalysis());
                String kp = ai.getString("knowledgePoint");
                if (kp == null || kp.isEmpty()) continue;

                KnowledgePoint point = new KnowledgePoint();
                point.setStudentId(studentId);
                point.setPointName(kp);
                point.setTotalCount(1);
                point.setCorrectCount(ha.getIsCorrect() != null && ha.getIsCorrect() == 1 ? 1 : 0);
                knowledgePointMapper.upsert(point);
            } catch (Exception ignored) {}
        }
    }

    @Override
    public HomeworkResultVO getHomeworkResult(Long recordId, Long userId) {
        HomeworkRecord record = homeworkRecordMapper.findById(recordId);
        if (record == null) {
            throw new RuntimeException("记录不存在");
        }

        Homework homework = homeworkMapper.findById(record.getHomeworkId());
        List<HomeworkAnswer> haList = homeworkAnswerMapper.findByRecordId(recordId);
        List<HomeworkQuestion> hqList = homeworkQuestionMapper.findByHomeworkId(record.getHomeworkId());

        int totalScoreVal = hqList.stream().mapToInt(HomeworkQuestion::getScore).sum();

        HomeworkResultVO vo = new HomeworkResultVO();
        vo.setRecordId(recordId);
        vo.setHomeworkId(homework.getId());
        vo.setHomeworkTitle(homework.getTitle());
        vo.setScore(record.getScore());
        vo.setTotalScore(totalScoreVal);
        vo.setStartTime(record.getStartTime());
        vo.setSubmitTime(record.getSubmitTime());

        List<HomeworkResultVO.AnswerDetailVO> details = new ArrayList<>();
        for (HomeworkAnswer ha : haList) {
            Question q = questionMapper.findById(ha.getQuestionId());
            if (q == null) continue;
            HomeworkResultVO.AnswerDetailVO detail = new HomeworkResultVO.AnswerDetailVO();
            detail.setQuestionId(q.getId());
            detail.setType(q.getType());
            detail.setContent(q.getContent());
            detail.setOptionsJson(q.getOptionsJson());
            detail.setCorrectAnswer(q.getAnswer());
            detail.setUserAnswer(ha.getUserAnswer());
            detail.setIsCorrect(ha.getIsCorrect());
            detail.setScore(ha.getScore());
            detail.setAnalysis(q.getAnalysis());
            detail.setAiAnalysis(ha.getAiAnalysis());
            details.add(detail);
        }
        vo.setDetails(details);
        return vo;
    }

    @Override
    public List<HomeworkStudentVO> getHomeworkReview(Long homeworkId) {
        List<HomeworkRecord> records = homeworkRecordMapper.findByHomeworkId(homeworkId);
        List<HomeworkQuestion> hqList = homeworkQuestionMapper.findByHomeworkId(homeworkId);
        int totalScore = hqList.stream().mapToInt(HomeworkQuestion::getScore).sum();

        List<HomeworkStudentVO> result = new ArrayList<>();
        for (HomeworkRecord record : records) {
            User student = userMapper.findById(record.getStudentId());
            List<HomeworkAnswer> answers = homeworkAnswerMapper.findByRecordId(record.getId());

            int correct = (int) answers.stream().filter(a -> a.getIsCorrect() != null && a.getIsCorrect() == 1).count();
            int wrong = (int) answers.stream().filter(a -> a.getIsCorrect() != null && a.getIsCorrect() == 0).count();

            HomeworkStudentVO vo = new HomeworkStudentVO();
            vo.setRecordId(record.getId());
            vo.setStudentId(record.getStudentId());
            vo.setStudentName(student != null ? student.getNickname() : "未知");
            vo.setScore(record.getScore());
            vo.setTotalScore(totalScore);
            vo.setSubmitTime(record.getSubmitTime());
            vo.setStatus(record.getStatus());
            vo.setCorrectCount(correct);
            vo.setWrongCount(wrong);
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<WrongAnswerStatVO> getHomeworkWrongStats(Long homeworkId) {
        List<HomeworkRecord> records = homeworkRecordMapper.findByHomeworkId(homeworkId);
        Map<Long, Integer> wrongCount = new HashMap<>();
        Map<Long, Integer> totalCount = new HashMap<>();

        for (HomeworkRecord record : records) {
            List<HomeworkAnswer> answers = homeworkAnswerMapper.findByRecordId(record.getId());
            for (HomeworkAnswer ha : answers) {
                totalCount.merge(ha.getQuestionId(), 1, Integer::sum);
                if (ha.getIsCorrect() != null && ha.getIsCorrect() == 0) {
                    wrongCount.merge(ha.getQuestionId(), 1, Integer::sum);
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

    private HomeworkVO toVO(Homework homework) {
        HomeworkVO vo = new HomeworkVO();
        vo.setId(homework.getId());
        vo.setClassId(homework.getClassId());
        vo.setTitle(homework.getTitle());
        vo.setSubject(homework.getSubject());
        vo.setDeadline(homework.getDeadline());
        vo.setCreateTime(homework.getCreateTime());

        ClassInfo ci = classInfoMapper.findById(homework.getClassId());
        vo.setClassName(ci != null ? ci.getClassName() : "未知");

        List<HomeworkQuestion> hqList = homeworkQuestionMapper.findByHomeworkId(homework.getId());
        vo.setQuestionCount(hqList.size());

        List<HomeworkRecord> records = homeworkRecordMapper.findByHomeworkId(homework.getId());
        vo.setSubmitCount((int) records.stream().filter(r -> "SUBMITTED".equals(r.getStatus())).count());

        return vo;
    }

    private HomeworkDetailVO toDetailVO(Homework homework, boolean includeAnswers) {
        HomeworkDetailVO vo = new HomeworkDetailVO();
        vo.setId(homework.getId());
        vo.setClassId(homework.getClassId());
        vo.setTitle(homework.getTitle());
        vo.setSubject(homework.getSubject());
        vo.setDeadline(homework.getDeadline());
        vo.setCreateTime(homework.getCreateTime());

        ClassInfo ci = classInfoMapper.findById(homework.getClassId());
        vo.setClassName(ci != null ? ci.getClassName() : "未知");

        List<HomeworkQuestion> hqList = homeworkQuestionMapper.findByHomeworkId(homework.getId());
        List<QuestionVO> questions = new ArrayList<>();
        for (HomeworkQuestion hq : hqList) {
            Question q = questionMapper.findById(hq.getQuestionId());
            if (q == null) continue;
            QuestionVO qv = new QuestionVO();
            qv.setId(q.getId());
            qv.setType(q.getType());
            qv.setSubject(q.getSubject());
            qv.setDifficulty(q.getDifficulty());
            qv.setContent(q.getContent());
            qv.setOptionsJson(q.getOptionsJson());
            qv.setScore(hq.getScore());
            if (includeAnswers) {
                qv.setAnswer(q.getAnswer());
                qv.setAnalysis(q.getAnalysis());
            }
            qv.setCreateTime(q.getCreateTime());
            questions.add(qv);
        }
        vo.setQuestions(questions);
        return vo;
    }

    @Override
    public java.util.List<HomeworkVO> getStudentPendingHomeworks(Long studentId) {
        List<HomeworkVO> result = new ArrayList<>();
        List<ClassStudent> classStudents = classStudentMapper.findByStudentId(studentId);
        Date now = new Date();

        for (ClassStudent cs : classStudents) {
            List<Homework> homeworks = homeworkMapper.findAllByClassId(cs.getClassId());
            for (Homework hw : homeworks) {
                // 跳过已过期的作业
                if (hw.getDeadline() != null && hw.getDeadline().before(now)) continue;

                // 检查是否已提交
                HomeworkRecord record = homeworkRecordMapper.findByHomeworkAndStudent(hw.getId(), studentId);
                if (record != null && "SUBMITTED".equals(record.getStatus())) continue;

                HomeworkVO vo = toVO(hw);
                result.add(vo);
            }
        }

        // 按截止时间升序排列
        result.sort(Comparator.comparing(HomeworkVO::getDeadline, Comparator.nullsLast(Comparator.naturalOrder())));
        return result;
    }
}
