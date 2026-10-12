package com.javapro.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单树节点(管理端树表 + 前端路由复用)
 */
@Data
@Schema(description = "菜单树节点")
public class MenuTreeVO {

    @Schema(description = "菜单 ID")
    private Long id;

    @Schema(description = "菜单名称")
    private String menuName;

    @Schema(description = "父菜单 ID")
    private Long parentId;

    @Schema(description = "类型:M 目录 C 菜单 F 按钮")
    private String menuType;

    @Schema(description = "路由地址")
    private String path;

    @Schema(description = "前端组件路径")
    private String component;

    @Schema(description = "权限标识")
    private String perms;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "显示顺序")
    private Integer orderNum;

    @Schema(description = "显示状态:0 显示 1 隐藏")
    private String visible;

    @Schema(description = "子菜单")
    private List<MenuTreeVO> children = new ArrayList<>();
}
