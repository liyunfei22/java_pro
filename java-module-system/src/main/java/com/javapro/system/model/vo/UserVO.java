package com.javapro.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息响应(不含密码)
 */
@Data
@Schema(description = "用户信息")
public class UserVO {

    @Schema(description = "用户 ID")
    private Long id;

    @Schema(description = "部门 ID")
    private Long deptId;

    @Schema(description = "部门名称")
    private String deptName;

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "用户昵称")
    private String nickname;

    private String email;

    private String phone;

    @Schema(description = "状态:0 正常 1 停用")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    private String remark;
}
