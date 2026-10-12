package com.javapro.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 当前登录用户信息(/auth/me)
 */
@Data
@Schema(description = "当前登录用户信息")
public class UserInfoVO {

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "部门 ID")
    private Long deptId;

    @Schema(description = "是否超级管理员")
    private boolean admin;

    @Schema(description = "角色标识列表")
    private List<String> roles;

    @Schema(description = "权限标识列表")
    private List<String> permissions;
}
