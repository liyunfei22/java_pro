package com.javapro.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 部门树节点
 */
@Data
@Schema(description = "部门树节点")
public class DeptTreeVO {

    @Schema(description = "部门 ID")
    private Long id;

    @Schema(description = "父部门 ID")
    private Long parentId;

    @Schema(description = "部门名称")
    private String deptName;

    @Schema(description = "显示顺序")
    private Integer orderNum;

    @Schema(description = "状态:0 正常 1 停用")
    private String status;

    @Schema(description = "下级部门")
    private List<DeptTreeVO> children = new ArrayList<>();
}
