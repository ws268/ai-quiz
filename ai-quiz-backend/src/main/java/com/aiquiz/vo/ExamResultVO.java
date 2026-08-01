package com.aiquiz.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class ExamResultVO {
    private Long recordId;
    private Long examId;
    private String examTitle;
    private BigDecimal score;
    private Integer totalScore;
    private Date startTime;
    private Date endTime;
    private List<AnswerDetailVO> details;

    @Data
    public static class AnswerDetailVO {
        private Long questionId;
        private String type;
        private String content;
        private String optionsJson;
        private String correctAnswer;
        private String userAnswer;
        private Integer isCorrect;
        private BigDecimal score;
        private String analysis;
        private String aiAnalysis;
    }
}
