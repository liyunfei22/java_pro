package com.javapro.system.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求
 */
@Data
@Schema(description = "登录请求")
public class LoginBody {

    @Schema(description = "登录账号", example = "admin")
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "登录密码", example = "admin123")
    @NotBlank(message = "密码不能为空")
    private String password;

    @Schema(description = "验证码 ID(GET /auth/captcha 返回),security.captcha.enabled=true 时必填")
    private String captchaId;

    @Schema(description = "验证码文本")
    private String captchaCode;
}
