package com.javapro.system.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 给用户分配角色请求
 */
@Data
@Schema(description = "给用户分配角色请求")
public class AssignRoleDTO {

    @Schema(description = "角色 ID 列表,空列表表示清空角色")
    @NotNull(message = "角色列表不能为 null")
    private List<Long> roleIds;
}
