package com.aiquiz.vo;

import lombok.Data;
import java.util.Date;

@Data
public class QuestionVO {
    private Long id;
    private String type;
    private String subject;
    private Integer difficulty;
    private String content;
    private String optionsJson;
    private String answer;
    private String analysis;
    private Integer score;
    private Date createTime;
}
