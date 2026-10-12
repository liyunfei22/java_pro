package com.javapro.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.javapro.framework.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜单权限实体(对应表 sys_menu)。
 * <p>一张表承载三级结构:M 目录 / C 菜单页面 / F 按钮权限,
 * F 节点的 perms 字段即接口权限标识(如 system:user:add)。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 父菜单 ID,根节点为 0 */
    private Long parentId;

    /** 菜单名称 */
    private String menuName;

    /** 类型:M 目录 C 菜单 F 按钮 */
    private String menuType;

    /** 路由地址 */
    private String path;

    /** 前端组件路径 */
    private String component;

    /** 权限标识,如 system:user:list */
    private String perms;

    /** 图标 */
    private String icon;

    /** 显示顺序 */
    private Integer orderNum;

    /** 显示状态:0 显示 1 隐藏 */
    private String visible;

    /** 状态:0 正常 1 停用 */
    private String status;
}
