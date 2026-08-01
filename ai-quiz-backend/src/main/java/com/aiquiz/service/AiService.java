package com.aiquiz.service;

import com.aiquiz.dto.AiGenerateDTO;
import com.aiquiz.dto.AiGradeDTO;
import com.aiquiz.dto.AiImageGradeDTO;
import com.aiquiz.entity.Question;
import java.util.List;
import java.util.Map;

public interface AiService {
    List<Question> generateQuestions(AiGenerateDTO dto, Long userId);
    String gradeShortAnswer(String question, String standardAnswer, String userAnswer);
    Map<String, Object> searchQuestions(String inputText, String imageBase64);
    String analyzeWrongAnswer(String question, String options, String correctAnswer, String userAnswer);
    Map<String, Object> gradeQuestion(AiGradeDTO dto);
    Map<String, Object> gradeFromImage(AiImageGradeDTO dto);
    List<Map<String, Object>> validateGeneratedQuestions(String rawQuestionsJson, AiGenerateDTO dto);
}
