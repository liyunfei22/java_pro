package com.javapro.system.model.dto;

import com.javapro.common.validation.ValidGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增/编辑角色请求(编辑时 id 必填)
 */
@Data
@Schema(description = "新增/编辑角色请求")
public class RoleDTO {

    @Schema(description = "角色 ID(编辑时必填)")
    @NotNull(message = "角色 ID 不能为空", groups = ValidGroup.Edit.class)
    private Long id;

    @Schema(description = "角色名称")
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 50, message = "角色名称最长 50 个字符")
    private String roleName;

    @Schema(description = "角色标识,如 common")
    @NotBlank(message = "角色标识不能为空")
    @Pattern(regexp = "^[A-Za-z][A-Za-z0-9_]*$", message = "角色标识必须以字母开头,只能包含字母数字下划线")
    private String roleKey;

    @Schema(description = "显示顺序")
    private Integer orderNum;

    @Schema(description = "状态:0 正常 1 停用")
    @Pattern(regexp = "^[01]$", message = "状态值只能为 0 或 1")
    private String status;

    @Schema(description = "备注")
    private String remark;
}
