package com.aiquiz.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class QuestionDTO {
    private Long id;
    @NotBlank(message = "题目类型不能为空")
    private String type;
    @NotBlank(message = "科目不能为空")
    private String subject;
    @NotNull(message = "难度不能为空")
    private Integer difficulty;
    @NotBlank(message = "题目内容不能为空")
    private String content;
    private String optionsJson;
    @NotBlank(message = "答案不能为空")
    private String answer;
    private String analysis;
}
