package com.aiquiz.vo;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class HomeworkDetailVO {
    private Long id;
    private Long classId;
    private String className;
    private String title;
    private String subject;
    private Date deadline;
    private Date createTime;
    private List<QuestionVO> questions;
}
