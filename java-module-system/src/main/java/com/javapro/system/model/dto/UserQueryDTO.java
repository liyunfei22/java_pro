package com.javapro.system.model.dto;

import com.javapro.common.result.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户分页查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户分页查询条件")
public class UserQueryDTO extends PageParam {

    @Schema(description = "登录账号(模糊匹配)")
    private String username;

    @Schema(description = "状态:0 正常 1 停用")
    private String status;

    @Schema(description = "部门 ID")
    private Long deptId;
}
