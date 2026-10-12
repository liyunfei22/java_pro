package com.javapro.system.model.dto;

import com.javapro.common.validation.ValidGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增/编辑字典数据请求(编辑时 id 必填)
 */
@Data
@Schema(description = "新增/编辑字典数据请求")
public class DictDataDTO {

    @Schema(description = "字典数据 ID(编辑时必填)")
    @NotNull(message = "字典数据 ID 不能为空", groups = ValidGroup.Edit.class)
    private Long id;

    @Schema(description = "所属字典类型")
    @NotBlank(message = "字典类型不能为空")
    @Size(max = 100)
    private String dictType;

    @Schema(description = "字典标签,如\"男\"")
    @NotBlank(message = "字典标签不能为空")
    @Size(max = 100)
    private String dictLabel;

    @Schema(description = "字典键值,如\"0\"")
    @NotBlank(message = "字典键值不能为空")
    @Size(max = 100)
    private String dictValue;

    @Schema(description = "显示顺序")
    private Integer orderNum;

    @Schema(description = "状态:0 正常 1 停用")
    @Pattern(regexp = "^[01]$", message = "状态值只能为 0 或 1")
    private String status;

    @Schema(description = "备注")
    private String remark;
}
