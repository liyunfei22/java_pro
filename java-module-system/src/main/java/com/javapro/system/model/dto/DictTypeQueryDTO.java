package com.javapro.system.model.dto;

import com.javapro.common.result.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典类型分页查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "字典类型分页查询条件")
public class DictTypeQueryDTO extends PageParam {

    @Schema(description = "字典名称(模糊匹配)")
    private String dictName;

    @Schema(description = "字典类型(模糊匹配)")
    private String dictType;

    @Schema(description = "状态:0 正常 1 停用")
    private String status;
}
