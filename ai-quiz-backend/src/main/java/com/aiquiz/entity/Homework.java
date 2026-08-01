package com.aiquiz.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Homework {
    private Long id;
    private Long classId;
    private String title;
    private String subject;
    private Date deadline;
    private Long createdBy;
    private Date createTime;
}
