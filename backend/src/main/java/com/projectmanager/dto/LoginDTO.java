package com.projectmanager.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginDTO {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    private Boolean remember;

    private String captchaId;

    @NotBlank(message = "验证码不能为空")
    private String captchaAnswer;
}
