package com.aiquiz.entity;

import lombok.Data;

@Data
public class ExamQuestion {
    private Long id;
    private Long examId;
    private Long questionId;
    private Integer score;
    private Integer sortOrder;
}
