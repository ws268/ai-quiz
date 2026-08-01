package com.aiquiz.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class ExamRecordVO {
    private Long id;
    private Long examId;
    private String examTitle;
    private BigDecimal score;
    private Integer totalScore;
    private Date startTime;
    private Date endTime;
    private String status;
}
