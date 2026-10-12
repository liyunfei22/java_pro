package com.javapro.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.javapro.framework.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户实体(对应表 sys_user)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 部门 ID */
    private Long deptId;

    /** 登录账号(唯一) */
    private String username;

    /** 密码(BCrypt 密文)。只允许入参反序列化,禁止序列化输出 */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    /** 用户昵称 */
    private String nickname;

    private String email;

    private String phone;

    /** 头像地址 */
    private String avatar;

    /** 状态:0 正常 1 停用 */
    private String status;

    private String remark;

    /** 是否超级管理员(userId=1 内置账号) */
    public boolean isSuperAdmin() {
        return this.id != null && this.id == 1L;
    }
}
