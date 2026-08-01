package com.aiquiz.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class ExamDetailVO {
    private Long id;
    private String title;
    private String subject;
    private Integer totalScore;
    private Integer duration;
    private Date createTime;
    private List<QuestionVO> questions;
}
