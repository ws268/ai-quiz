package com.aiquiz.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class AiImageGradeDTO {
    @NotBlank(message = "图片不能为空")
    private String imageBase64;
    private String subject;
}
