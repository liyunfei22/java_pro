package com.javapro.system.model.dto;

import com.javapro.common.result.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文件分页查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "文件分页查询条件")
public class FileQueryDTO extends PageParam {

    @Schema(description = "文件名(模糊匹配)")
    private String fileName;

    @Schema(description = "上传人(模糊匹配)")
    private String createBy;
}
