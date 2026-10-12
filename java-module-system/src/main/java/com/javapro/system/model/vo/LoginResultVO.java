package com.javapro.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 登录/刷新令牌响应
 */
@Data
@Builder
@Schema(description = "登录/刷新令牌响应")
public class LoginResultVO {

    @Schema(description = "访问令牌,有效期 2 小时")
    private String accessToken;

    @Schema(description = "刷新令牌,有效期 7 天,用于 accessToken 过期后换新")
    private String refreshToken;

    @Schema(description = "令牌类型,请求头使用:Authorization: Bearer {accessToken}")
    private String tokenType;

    @Schema(description = "accessToken 有效期(秒)")
    private long expiresIn;
}
