package com.javapro.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 字典数据精简视图(供下拉框等场景使用,会进入 Redis 缓存)
 */
@Data
@Schema(description = "字典数据(缓存视图)")
public class DictDataVO {

    @Schema(description = "字典标签,如\"男\"")
    private String dictLabel;

    @Schema(description = "字典键值,如\"0\"")
    private String dictValue;

    @Schema(description = "显示顺序")
    private Integer orderNum;

    @Schema(description = "状态:0 正常 1 停用")
    private String status;
}
