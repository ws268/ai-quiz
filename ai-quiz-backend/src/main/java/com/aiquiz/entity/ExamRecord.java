package com.aiquiz.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class ExamRecord {
    private Long id;
    private Long examId;
    private Long userId;
    private BigDecimal score;
    private Date startTime;
    private Date endTime;
    private String status;
}
