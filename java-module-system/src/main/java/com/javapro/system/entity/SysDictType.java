package com.javapro.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.javapro.framework.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典类型实体(对应表 sys_dict_type)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_type")
public class SysDictType extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 字典名称,如"用户性别" */
    private String dictName;

    /** 字典类型(唯一),如 sys_user_sex */
    private String dictType;

    /** 状态:0 正常 1 停用 */
    private String status;

    private String remark;
}
