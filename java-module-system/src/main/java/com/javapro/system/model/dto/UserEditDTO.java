package com.javapro.system.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 编辑用户请求(用户名与密码不允许在此修改)
 */
@Data
@Schema(description = "编辑用户请求")
public class UserEditDTO {

    @Schema(description = "用户 ID")
    @NotNull(message = "用户 ID 不能为空")
    private Long id;

    @Schema(description = "用户昵称")
    @NotBlank(message = "昵称不能为空")
    @Size(max = 30, message = "昵称最长 30 个字符")
    private String nickname;

    @Schema(description = "部门 ID")
    private Long deptId;

    @Schema(description = "邮箱")
    @Email(message = "邮箱格式不正确")
    private String email;

    @Schema(description = "手机号")
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Schema(description = "状态:0 正常 1 停用")
    @Pattern(regexp = "^[01]$", message = "状态值只能为 0 或 1")
    private String status;

    @Schema(description = "备注")
    private String remark;
}
