package com.aiquiz.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Question {
    private Long id;
    private String type;
    private String subject;
    private Integer difficulty;
    private String content;
    private String optionsJson;
    private String answer;
    private String analysis;
    private Long createdBy;
    private Date createTime;
}
