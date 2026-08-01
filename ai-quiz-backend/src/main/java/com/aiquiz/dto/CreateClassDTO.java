package com.aiquiz.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class CreateClassDTO {
    @NotBlank(message = "班级名称不能为空")
    private String className;
    private String description;
}
