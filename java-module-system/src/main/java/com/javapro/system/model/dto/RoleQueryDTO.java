package com.javapro.system.model.dto;

import com.javapro.common.result.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色分页查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "角色分页查询条件")
public class RoleQueryDTO extends PageParam {

    @Schema(description = "角色名称(模糊匹配)")
    private String roleName;

    @Schema(description = "角色标识(模糊匹配)")
    private String roleKey;

    @Schema(description = "状态:0 正常 1 停用")
    private String status;
}
