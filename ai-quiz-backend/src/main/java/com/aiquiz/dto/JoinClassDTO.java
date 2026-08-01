package com.aiquiz.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class JoinClassDTO {
    @NotBlank(message = "邀请码不能为空")
    private String inviteCode;
}
