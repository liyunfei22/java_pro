package com.javapro.system.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志实体(对应表 sys_oper_log)。
 * <p>由 @OperLog 注解 + AOP 切面异步写入,只增不改,无逻辑删除。</p>
 */
@Data
@TableName("sys_oper_log")
public class SysOperLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 操作模块 */
    private String module;

    /** 操作描述 */
    private String description;

    /** 请求方式 GET/POST/PUT/DELETE */
    private String requestMethod;

    /** 请求 URI */
    private String requestUri;

    /** 操作人账号 */
    private String operName;

    /** 操作人 IP */
    private String operIp;

    /** 请求参数(敏感字段已脱敏) */
    private String operParam;

    /** 操作结果:0 成功 1 失败 */
    private Integer status;

    /** 错误消息 */
    private String errorMsg;

    /** 耗时(毫秒) */
    private Long costMs;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
