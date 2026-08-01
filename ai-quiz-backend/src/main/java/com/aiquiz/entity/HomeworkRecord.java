package com.aiquiz.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class HomeworkRecord {
    private Long id;
    private Long homeworkId;
    private Long studentId;
    private BigDecimal score;
    private Date startTime;
    private Date submitTime;
    private String status;
}
