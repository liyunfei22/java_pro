package com.javapro.system.model.dto;

import com.javapro.common.result.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作日志分页查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "操作日志分页查询条件")
public class OperLogQueryDTO extends PageParam {

    @Schema(description = "操作模块(模糊匹配)")
    private String module;

    @Schema(description = "操作人(模糊匹配)")
    private String operName;

    @Schema(description = "操作结果:0 成功 1 失败")
    private Integer status;
}
