package com.aiquiz.entity;

import lombok.Data;
import java.util.Date;

@Data
public class ExamAssignment {
    private Long id;
    private Long examId;
    private Long classId;
    private Date deadline;
    private Long assignedBy;
    private Date createTime;
}
