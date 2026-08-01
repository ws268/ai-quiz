package com.aiquiz.vo;

import lombok.Data;

@Data
public class WrongAnswerStatVO {
    private Long questionId;
    private String content;
    private String type;
    private String answer;
    private Integer wrongCount;
    private Integer totalCount;
    private Double wrongRate;
}
