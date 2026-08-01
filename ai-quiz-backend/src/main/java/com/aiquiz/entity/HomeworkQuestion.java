package com.aiquiz.entity;

import lombok.Data;

@Data
public class HomeworkQuestion {
    private Long id;
    private Long homeworkId;
    private Long questionId;
    private Integer score;
    private Integer sortOrder;
}
