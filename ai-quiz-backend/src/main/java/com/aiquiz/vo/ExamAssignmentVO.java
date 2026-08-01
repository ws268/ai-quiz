package com.aiquiz.vo;

import lombok.Data;
import java.util.Date;

@Data
public class ExamAssignmentVO {
    private Long assignmentId;
    private Long examId;
    private String examTitle;
    private String subject;
    private Integer totalScore;
    private Integer duration;
    private Long classId;
    private String className;
    private Date deadline;
    private Date assignedTime;
}
