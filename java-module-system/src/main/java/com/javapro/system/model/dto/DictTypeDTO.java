package com.javapro.system.model.dto;

import com.javapro.common.validation.ValidGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增/编辑字典类型请求(编辑时 id 必填)
 */
@Data
@Schema(description = "新增/编辑字典类型请求")
public class DictTypeDTO {

    @Schema(description = "字典类型 ID(编辑时必填)")
    @NotNull(message = "字典类型 ID 不能为空", groups = ValidGroup.Edit.class)
    private Long id;

    @Schema(description = "字典名称")
    @NotBlank(message = "字典名称不能为空")
    @Size(max = 100, message = "字典名称最长 100 个字符")
    private String dictName;

    @Schema(description = "字典类型标识,如 sys_user_sex")
    @NotBlank(message = "字典类型标识不能为空")
    @Size(max = 100, message = "字典类型标识最长 100 个字符")
    @Pattern(regexp = "^[A-Za-z][A-Za-z0-9_]*$", message = "字典类型必须以字母开头,只能包含字母数字下划线")
    private String dictType;

    @Schema(description = "状态:0 正常 1 停用")
    @Pattern(regexp = "^[01]$", message = "状态值只能为 0 或 1")
    private String status;

    @Schema(description = "备注")
    private String remark;
}
