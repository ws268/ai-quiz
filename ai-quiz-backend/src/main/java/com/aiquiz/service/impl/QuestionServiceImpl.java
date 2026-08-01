package com.aiquiz.service.impl;

import com.aiquiz.common.PageResult;
import com.aiquiz.dto.QuestionDTO;
import com.aiquiz.entity.Question;
import com.aiquiz.mapper.*;
import com.aiquiz.service.QuestionService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionServiceImpl implements QuestionService {

    private final QuestionMapper questionMapper;
    private final ExamQuestionMapper examQuestionMapper;
    private final HomeworkQuestionMapper homeworkQuestionMapper;
    private final AnswerRecordMapper answerRecordMapper;
    private final HomeworkAnswerMapper homeworkAnswerMapper;

    public QuestionServiceImpl(QuestionMapper questionMapper, ExamQuestionMapper examQuestionMapper,
                               HomeworkQuestionMapper homeworkQuestionMapper, AnswerRecordMapper answerRecordMapper,
                               HomeworkAnswerMapper homeworkAnswerMapper) {
        this.questionMapper = questionMapper;
        this.examQuestionMapper = examQuestionMapper;
        this.homeworkQuestionMapper = homeworkQuestionMapper;
        this.answerRecordMapper = answerRecordMapper;
        this.homeworkAnswerMapper = homeworkAnswerMapper;
    }

    @Override
    public Question addQuestion(QuestionDTO dto, Long userId) {
        Question question = new Question();
        BeanUtils.copyProperties(dto, question);
        question.setCreatedBy(userId);
        questionMapper.insert(question);
        return question;
    }

    @Override
    @Transactional
    public void updateQuestion(QuestionDTO dto, Long userId) {
        Question existing = questionMapper.findById(dto.getId());
        if (existing == null) {
            throw new RuntimeException("题目不存在");
        }
        if (existing.getCreatedBy() != null && !existing.getCreatedBy().equals(userId)) {
            throw new RuntimeException("只能修改自己创建的题目");
        }
        Question question = new Question();
        BeanUtils.copyProperties(dto, question);
        questionMapper.update(question);
    }

    @Override
    @Transactional
    public void deleteQuestion(Long id, Long userId) {
        Question existing = questionMapper.findById(id);
        if (existing == null) {
            throw new RuntimeException("题目不存在");
        }
        if (existing.getCreatedBy() != null && !existing.getCreatedBy().equals(userId)) {
            throw new RuntimeException("只能删除自己创建的题目");
        }
        examQuestionMapper.deleteByQuestionId(id);
        homeworkQuestionMapper.deleteByQuestionId(id);
        answerRecordMapper.deleteByQuestionId(id);
        homeworkAnswerMapper.deleteByQuestionId(id);
        questionMapper.deleteById(id);
    }

    @Override
    public PageResult<Question> getQuestionPage(String type, String subject, Integer difficulty, String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<Question> records = questionMapper.findByPage(type, subject, difficulty, keyword, offset, size);
        long total = questionMapper.countByCondition(type, subject, difficulty, keyword);
        return PageResult.of(records, total, size, page);
    }

    @Override
    public Question getQuestionById(Long id) {
        return questionMapper.findById(id);
    }

    @Override
    public List<Question> batchAddQuestions(List<QuestionDTO> dtos, Long userId) {
        List<Question> result = new ArrayList<>();
        for (QuestionDTO dto : dtos) {
            result.add(addQuestion(dto, userId));
        }
        return result;
    }
}
