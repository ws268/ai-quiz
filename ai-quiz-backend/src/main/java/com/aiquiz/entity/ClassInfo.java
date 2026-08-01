package com.aiquiz.entity;

import lombok.Data;
import java.util.Date;

@Data
public class ClassInfo {
    private Long id;
    private Long teacherId;
    private String className;
    private String inviteCode;
    private String description;
    private Date createTime;
}
