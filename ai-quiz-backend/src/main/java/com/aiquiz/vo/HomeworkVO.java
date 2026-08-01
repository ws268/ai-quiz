package com.aiquiz.vo;

import lombok.Data;
import java.util.Date;

@Data
public class HomeworkVO {
    private Long id;
    private Long classId;
    private String className;
    private String title;
    private String subject;
    private Date deadline;
    private Date createTime;
    private Integer questionCount;
    private Integer submitCount;
    private String status;
}
