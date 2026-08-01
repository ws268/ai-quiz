package com.aiquiz.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class AiGradeDTO {
    @NotBlank(message = "题目内容不能为空")
    private String question;
    @NotBlank(message = "题目类型不能为空")
    private String type;
    private String optionsJson;
    @NotBlank(message = "标准答案不能为空")
    private String standardAnswer;
    @NotBlank(message = "学生答案不能为空")
    private String userAnswer;
}
