package com.javapro.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.javapro.framework.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典数据实体(对应表 sys_dict_data)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_data")
public class SysDictData extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属字典类型 */
    private String dictType;

    /** 字典标签,如"男" */
    private String dictLabel;

    /** 字典键值,如"0" */
    private String dictValue;

    /** 显示顺序 */
    private Integer orderNum;

    /** 状态:0 正常 1 停用 */
    private String status;

    private String remark;
}
