package com.aiquiz.entity;

import lombok.Data;
import java.util.Date;

@Data
public class KnowledgePoint {
    private Long id;
    private Long studentId;
    private String pointName;
    private Integer totalCount;
    private Integer correctCount;
    private Date updateTime;
}
