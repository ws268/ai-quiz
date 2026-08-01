package com.aiquiz.service;

import com.aiquiz.common.PageResult;
import com.aiquiz.dto.QuestionDTO;
import com.aiquiz.entity.Question;
import java.util.List;

public interface QuestionService {
    Question addQuestion(QuestionDTO dto, Long userId);
    void updateQuestion(QuestionDTO dto, Long userId);
    void deleteQuestion(Long id, Long userId);
    PageResult<Question> getQuestionPage(String type, String subject, Integer difficulty, String keyword, int page, int size);
    Question getQuestionById(Long id);
    List<Question> batchAddQuestions(List<QuestionDTO> dtos, Long userId);
}
