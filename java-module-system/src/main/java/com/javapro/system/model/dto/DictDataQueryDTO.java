package com.javapro.system.model.dto;

import com.javapro.common.result.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典数据分页查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "字典数据分页查询条件")
public class DictDataQueryDTO extends PageParam {

    @Schema(description = "所属字典类型(精确匹配)")
    private String dictType;

    @Schema(description = "字典标签(模糊匹配)")
    private String dictLabel;

    @Schema(description = "状态:0 正常 1 停用")
    private String status;
}
