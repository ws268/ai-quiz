package com.aiquiz.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class HomeworkStudentVO {
    private Long recordId;
    private Long studentId;
    private String studentName;
    private BigDecimal score;
    private Integer totalScore;
    private Date submitTime;
    private String status;
    private Integer correctCount;
    private Integer wrongCount;
}
