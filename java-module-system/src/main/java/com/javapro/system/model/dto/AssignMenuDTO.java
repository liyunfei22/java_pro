package com.javapro.system.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 给角色分配菜单权限请求
 */
@Data
@Schema(description = "给角色分配菜单权限请求")
public class AssignMenuDTO {

    @Schema(description = "菜单 ID 列表,空列表表示清空权限")
    @NotNull(message = "菜单列表不能为 null")
    private List<Long> menuIds;
}
