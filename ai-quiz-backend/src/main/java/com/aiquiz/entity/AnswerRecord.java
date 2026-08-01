package com.aiquiz.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AnswerRecord {
    private Long id;
    private Long recordId;
    private Long questionId;
    private String userAnswer;
    private Integer isCorrect;
    private BigDecimal score;
    private String aiAnalysis;
}
