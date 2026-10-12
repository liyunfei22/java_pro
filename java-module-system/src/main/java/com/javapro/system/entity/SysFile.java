package com.javapro.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.javapro.framework.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文件元数据实体(对应表 sys_file),文件本体存于 MinIO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_file")
public class SysFile extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 原始文件名 */
    private String fileName;

    /** MinIO 对象键(存储路径) */
    private String objectKey;

    /** 存储桶 */
    private String bucketName;

    /** 文件大小(字节) */
    private Long fileSize;

    /** MIME 类型 */
    private String contentType;
}
