package com.aiquiz.service.impl;

import com.aiquiz.common.PageResult;
import com.aiquiz.dto.SubmitAnswerDTO;
import com.aiquiz.entity.*;
import com.aiquiz.mapper.*;
import com.aiquiz.service.AiService;
import com.aiquiz.service.ExamRecordService;
import com.aiquiz.vo.ExamRecordVO;
import com.aiquiz.vo.ExamResultVO;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExamRecordServiceImpl implements ExamRecordService {

    private final ExamRecordMapper examRecordMapper;
    private final AnswerRecordMapper answerRecordMapper;
    private final ExamMapper examMapper;
    private final ExamQuestionMapper examQuestionMapper;
    private final QuestionMapper questionMapper;
    private final AiService aiService;

    public ExamRecordServiceImpl(ExamRecordMapper examRecordMapper, AnswerRecordMapper answerRecordMapper,
                                  ExamMapper examMapper, ExamQuestionMapper examQuestionMapper,
                                  QuestionMapper questionMapper, AiService aiService) {
        this.examRecordMapper = examRecordMapper;
        this.answerRecordMapper = answerRecordMapper;
        this.examMapper = examMapper;
        this.examQuestionMapper = examQuestionMapper;
        this.questionMapper = questionMapper;
        this.aiService = aiService;
    }

    @Override
    public ExamRecord startExam(Long examId, Long userId) {
        Exam exam = examMapper.findById(examId);
        if (exam == null) {
            throw new RuntimeException("试卷不存在");
        }
        ExamRecord record = new ExamRecord();
        record.setExamId(examId);
        record.setUserId(userId);
        record.setStatus("IN_PROGRESS");
        record.setStartTime(new Date());
        examRecordMapper.insert(record);
        return record;
    }

    @Override
    @Transactional
    public ExamResultVO submitExam(Long recordId, SubmitAnswerDTO dto, Long userId) {
        ExamRecord record = examRecordMapper.findById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new RuntimeException("答题记录不存在");
        }
        if ("SUBMITTED".equals(record.getStatus())) {
            throw new RuntimeException("已提交过答卷");
        }

        Exam exam = examMapper.findById(record.getExamId());
        List<ExamQuestion> eqList = examQuestionMapper.findByExamId(exam.getId());
        Map<Long, ExamQuestion> eqMap = eqList.stream()
                .collect(Collectors.toMap(ExamQuestion::getQuestionId, e -> e));

        List<AnswerRecord> answerRecords = new ArrayList<>();
        BigDecimal totalScore = BigDecimal.ZERO;

        for (SubmitAnswerDTO.AnswerItem item : dto.getAnswers()) {
            Question question = questionMapper.findById(item.getQuestionId());
            if (question == null) continue;

            ExamQuestion eq = eqMap.get(item.getQuestionId());
            if (eq == null) continue;

            AnswerRecord ar = new AnswerRecord();
            ar.setRecordId(recordId);
            ar.setQuestionId(item.getQuestionId());
            ar.setUserAnswer(item.getUserAnswer());

            if ("SHORT_ANSWER".equals(question.getType())) {
                String aiResponse = aiService.gradeShortAnswer(question.getContent(), question.getAnswer(), item.getUserAnswer());
                try {
                    // Try parsing as structured JSON with step analysis
                    String jsonStr = aiResponse.trim();
                    if (jsonStr.startsWith("```")) {
                        jsonStr = jsonStr.replaceAll("```json?", "").replaceAll("```", "").trim();
                    }
                    int start = jsonStr.indexOf('{');
                    int end = jsonStr.lastIndexOf('}');
                    if (start >= 0 && end > start) {
                        jsonStr = jsonStr.substring(start, end + 1);
                    }
                    JSONObject aiResult = JSON.parseObject(jsonStr);
                    double pct = aiResult.getIntValue("score") / 100.0;
                    BigDecimal score = BigDecimal.valueOf(pct).multiply(BigDecimal.valueOf(eq.getScore()));
                    ar.setScore(score);
                    ar.setIsCorrect(pct >= 0.6 ? 1 : 0);
                    // Store the full AI analysis JSON for frontend rendering
                    ar.setAiAnalysis(jsonStr);
                    totalScore = totalScore.add(score);
                } catch (Exception e) {
                    // Fallback: try extracting a plain number
                    try {
                        String digits = aiResponse.replaceAll("[^0-9]", "");
                        if (!digits.isEmpty()) {
                            double pct = Double.parseDouble(digits.substring(0, Math.min(3, digits.length()))) / 100.0;
                            BigDecimal score = BigDecimal.valueOf(pct).multiply(BigDecimal.valueOf(eq.getScore()));
                            ar.setScore(score);
                            ar.setIsCorrect(pct >= 0.6 ? 1 : 0);
                            totalScore = totalScore.add(score);
                        } else {
                            ar.setScore(BigDecimal.ZERO);
                            ar.setIsCorrect(0);
                        }
                    } catch (NumberFormatException ex) {
                        ar.setScore(BigDecimal.ZERO);
                        ar.setIsCorrect(0);
                    }
                }
            } else {
                boolean correct = isAnswerCorrect(question, item.getUserAnswer());
                ar.setIsCorrect(correct ? 1 : 0);
                BigDecimal score = correct ? BigDecimal.valueOf(eq.getScore()) : BigDecimal.ZERO;
                ar.setScore(score);
                totalScore = totalScore.add(score);

                // For wrong choice questions, call AI to analyze the error
                if (!correct && item.getUserAnswer() != null && !item.getUserAnswer().trim().isEmpty()) {
                    try {
                        String aiAnalysis = aiService.analyzeWrongAnswer(
                                question.getContent(),
                                question.getOptionsJson(),
                                question.getAnswer(),
                                item.getUserAnswer()
                        );
                        String jsonStr = aiAnalysis.trim();
                        if (jsonStr.startsWith("```")) {
                            jsonStr = jsonStr.replaceAll("```json?", "").replaceAll("```", "").trim();
                        }
                        int s = jsonStr.indexOf('{');
                        int e = jsonStr.lastIndexOf('}');
                        if (s >= 0 && e > s) {
                            jsonStr = jsonStr.substring(s, e + 1);
                        }
                        ar.setAiAnalysis(jsonStr);
                    } catch (Exception ex) {
                        // AI analysis failed silently, not critical
                    }
                }
            }
            answerRecords.add(ar);
        }

        if (!answerRecords.isEmpty()) {
            answerRecordMapper.batchInsert(answerRecords);
        }

        record.setScore(totalScore);
        record.setEndTime(new Date());
        record.setStatus("SUBMITTED");
        examRecordMapper.update(record);

        return getResult(recordId, userId);
    }

    @Override
    public ExamResultVO getResult(Long recordId, Long userId) {
        ExamRecord record = examRecordMapper.findById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new RuntimeException("答题记录不存在");
        }

        Exam exam = examMapper.findById(record.getExamId());
        List<AnswerRecord> arList = answerRecordMapper.findByRecordId(recordId);

        ExamResultVO vo = new ExamResultVO();
        vo.setRecordId(recordId);
        vo.setExamId(exam.getId());
        vo.setExamTitle(exam.getTitle());
        vo.setScore(record.getScore());
        vo.setTotalScore(exam.getTotalScore());
        vo.setStartTime(record.getStartTime());
        vo.setEndTime(record.getEndTime());

        List<ExamResultVO.AnswerDetailVO> details = new ArrayList<>();
        for (AnswerRecord ar : arList) {
            Question q = questionMapper.findById(ar.getQuestionId());
            ExamResultVO.AnswerDetailVO detail = new ExamResultVO.AnswerDetailVO();
            detail.setQuestionId(q.getId());
            detail.setType(q.getType());
            detail.setContent(q.getContent());
            detail.setOptionsJson(q.getOptionsJson());
            detail.setCorrectAnswer(q.getAnswer());
            detail.setUserAnswer(ar.getUserAnswer());
            detail.setIsCorrect(ar.getIsCorrect());
            detail.setScore(ar.getScore());
            detail.setAnalysis(q.getAnalysis());
            detail.setAiAnalysis(ar.getAiAnalysis());
            details.add(detail);
        }
        vo.setDetails(details);
        return vo;
    }

    @Override
    public PageResult<ExamRecordVO> getMyRecords(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        List<ExamRecord> records = examRecordMapper.findByUserId(userId, offset, size);
        long total = examRecordMapper.countByUserId(userId);

        List<ExamRecordVO> vos = records.stream().map(r -> {
            ExamRecordVO vo = new ExamRecordVO();
            vo.setId(r.getId());
            vo.setExamId(r.getExamId());
            vo.setScore(r.getScore());
            vo.setStartTime(r.getStartTime());
            vo.setEndTime(r.getEndTime());
            vo.setStatus(r.getStatus());
            Exam exam = examMapper.findById(r.getExamId());
            if (exam != null) {
                vo.setExamTitle(exam.getTitle());
                vo.setTotalScore(exam.getTotalScore());
            }
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(vos, total, size, page);
    }

    private boolean isAnswerCorrect(Question question, String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) return false;
        String correct = question.getAnswer().trim().replaceAll("\\s+", "").toUpperCase();
        String user = userAnswer.trim().replaceAll("\\s+", "").toUpperCase();
        if ("TRUE_FALSE".equals(question.getType())) {
            return correct.equals(user);
        }
        if ("SINGLE_CHOICE".equals(question.getType())) {
            return correct.equals(user);
        }
        if ("MULTI_CHOICE".equals(question.getType())) {
            Set<String> correctSet = new TreeSet<>(Arrays.asList(correct.split(",")));
            Set<String> userSet = new TreeSet<>(Arrays.asList(user.split(",")));
            return correctSet.equals(userSet);
        }
        return correct.equals(user);
    }
}
