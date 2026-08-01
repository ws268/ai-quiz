package com.aiquiz.entity;

import lombok.Data;
import java.util.Date;

@Data
public class SearchRecord {
    private Long id;
    private Long userId;
    private String inputText;
    private String imageBase64;
    private String resultJson;
    private Integer questionCount;
    private Date createTime;
}
