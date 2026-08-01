package com.aiquiz.vo;

import lombok.Data;
import java.util.Date;

@Data
public class ClassVO {
    private Long id;
    private String className;
    private String inviteCode;
    private String description;
    private String teacherName;
    private Integer studentCount;
    private Date createTime;
}
