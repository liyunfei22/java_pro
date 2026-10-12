package com.javapro.system.model.dto;

import com.javapro.common.validation.ValidGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增/编辑菜单请求(编辑时 id 必填)
 */
@Data
@Schema(description = "新增/编辑菜单请求")
public class MenuDTO {

    @Schema(description = "菜单 ID(编辑时必填)")
    @NotNull(message = "菜单 ID 不能为空", groups = ValidGroup.Edit.class)
    private Long id;

    @Schema(description = "父菜单 ID,根节点传 0")
    @NotNull(message = "父菜单 ID 不能为空")
    private Long parentId;

    @Schema(description = "菜单名称")
    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 50, message = "菜单名称最长 50 个字符")
    private String menuName;

    @Schema(description = "类型:M 目录 C 菜单 F 按钮")
    @NotBlank(message = "菜单类型不能为空")
    @Pattern(regexp = "^[MCF]$", message = "菜单类型只能为 M/C/F")
    private String menuType;

    @Schema(description = "路由地址")
    @Size(max = 200, message = "路由地址最长 200 个字符")
    private String path;

    @Schema(description = "前端组件路径")
    @Size(max = 255, message = "组件路径最长 255 个字符")
    private String component;

    @Schema(description = "权限标识,如 system:user:add")
    @Size(max = 100, message = "权限标识最长 100 个字符")
    private String perms;

    @Schema(description = "图标")
    @Size(max = 50)
    private String icon;

    @Schema(description = "显示顺序")
    private Integer orderNum;

    @Schema(description = "显示状态:0 显示 1 隐藏")
    @Pattern(regexp = "^[01]$", message = "显示状态只能为 0 或 1")
    private String visible;

    @Schema(description = "状态:0 正常 1 停用")
    @Pattern(regexp = "^[01]$", message = "状态值只能为 0 或 1")
    private String status;
}
