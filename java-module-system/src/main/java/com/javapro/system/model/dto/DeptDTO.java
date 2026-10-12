package com.javapro.system.model.dto;

import com.javapro.common.validation.ValidGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增/编辑部门请求(编辑时 id 必填)
 */
@Data
@Schema(description = "新增/编辑部门请求")
public class DeptDTO {

    @Schema(description = "部门 ID(编辑时必填)")
    @NotNull(message = "部门 ID 不能为空", groups = ValidGroup.Edit.class)
    private Long id;

    @Schema(description = "父部门 ID,根节点传 0")
    @NotNull(message = "父部门 ID 不能为空")
    private Long parentId;

    @Schema(description = "部门名称")
    @NotBlank(message = "部门名称不能为空")
    @Size(max = 50, message = "部门名称最长 50 个字符")
    private String deptName;

    @Schema(description = "显示顺序")
    private Integer orderNum;

    @Schema(description = "状态:0 正常 1 停用")
    @Pattern(regexp = "^[01]$", message = "状态值只能为 0 或 1")
    private String status;
}
