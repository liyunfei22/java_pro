package com.javapro.system.controller;

import com.javapro.common.annotation.OperLog;
import com.javapro.common.annotation.RepeatSubmit;
import com.javapro.common.result.Result;
import com.javapro.common.validation.ValidGroup;
import com.javapro.system.entity.SysDept;
import com.javapro.system.model.dto.DeptDTO;
import com.javapro.system.model.vo.DeptTreeVO;
import com.javapro.system.service.SysDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 部门管理接口
 */
@Tag(name = "部门管理")
@RestController
@RequestMapping("/system/dept")
@RequiredArgsConstructor
public class SysDeptController {

    private final SysDeptService deptService;

    @Operation(summary = "部门树")
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:dept:list')")
    public Result<List<DeptTreeVO>> tree() {
        return Result.ok(deptService.tree());
    }

    @Operation(summary = "部门详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept:query')")
    public Result<SysDept> getDetail(@PathVariable Long id) {
        return Result.ok(deptService.getDetail(id));
    }

    @Operation(summary = "新增部门")
    @PostMapping
    @PreAuthorize("hasAuthority('system:dept:add')")
    @RepeatSubmit
    @OperLog(module = "部门管理", description = "新增部门")
    public Result<Long> create(@Validated(ValidGroup.Create.class) @RequestBody DeptDTO dto) {
        return Result.ok(deptService.create(dto));
    }

    @Operation(summary = "编辑部门")
    @PutMapping
    @PreAuthorize("hasAuthority('system:dept:edit')")
    @RepeatSubmit
    @OperLog(module = "部门管理", description = "编辑部门")
    public Result<Void> update(@Validated(ValidGroup.Edit.class) @RequestBody DeptDTO dto) {
        deptService.update(dto);
        return Result.ok();
    }

    @Operation(summary = "删除部门", description = "存在下级部门或部门下有用户时不允许删除")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept:remove')")
    @OperLog(module = "部门管理", description = "删除部门")
    public Result<Void> delete(@PathVariable Long id) {
        deptService.delete(id);
        return Result.ok();
    }
}
