package com.aiquiz.entity;

import lombok.Data;
import java.util.Date;

@Data
public class ClassStudent {
    private Long id;
    private Long classId;
    private Long studentId;
    private Date joinTime;
}
