package com.aiquiz.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Exam {
    private Long id;
    private String title;
    private String subject;
    private Integer totalScore;
    private Integer duration;
    private Long createdBy;
    private Date createTime;
}
