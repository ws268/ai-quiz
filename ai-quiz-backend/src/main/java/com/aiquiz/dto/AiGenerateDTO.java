package com.aiquiz.dto;

import lombok.Data;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class AiGenerateDTO {
    @NotBlank(message = "科目不能为空")
    private String subject;
    @NotBlank(message = "题目类型不能为空")
    private String type;
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "至少生成1道题")
    @Max(value = 10, message = "一次最多生成10道题")
    private Integer count;
    @NotNull(message = "难度不能为空")
    @Min(value = 1)
    @Max(value = 3)
    private Integer difficulty;
    private String knowledgePoint;
}
