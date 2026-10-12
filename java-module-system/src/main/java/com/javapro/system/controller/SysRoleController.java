package com.javapro.system.controller;

import com.javapro.common.annotation.OperLog;
import com.javapro.common.annotation.RepeatSubmit;
import com.javapro.common.result.PageResult;
import com.javapro.common.result.Result;
import com.javapro.common.validation.ValidGroup;
import com.javapro.system.entity.SysRole;
import com.javapro.system.model.dto.AssignMenuDTO;
import com.javapro.system.model.dto.RoleDTO;
import com.javapro.system.model.dto.RoleQueryDTO;
import com.javapro.system.service.SysRoleService;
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
 * 角色管理接口
 */
@Tag(name = "角色管理")
@RestController
@RequestMapping("/system/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService roleService;

    @Operation(summary = "角色分页列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:role:list')")
    public Result<PageResult<SysRole>> page(@Valid RoleQueryDTO query) {
        return Result.ok(roleService.page(query));
    }

    @Operation(summary = "全部可选角色", description = "下拉框数据,登录即可访问")
    @GetMapping("/options")
    public Result<List<SysRole>> options() {
        return Result.ok(roleService.listOptions());
    }

    @Operation(summary = "角色详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<SysRole> getDetail(@PathVariable Long id) {
        return Result.ok(roleService.getDetail(id));
    }

    @Operation(summary = "新增角色")
    @PostMapping
    @PreAuthorize("hasAuthority('system:role:add')")
    @RepeatSubmit
    @OperLog(module = "角色管理", description = "新增角色")
    public Result<Long> create(@Validated(ValidGroup.Create.class) @RequestBody RoleDTO dto) {
        return Result.ok(roleService.create(dto));
    }

    @Operation(summary = "编辑角色")
    @PutMapping
    @PreAuthorize("hasAuthority('system:role:edit')")
    @RepeatSubmit
    @OperLog(module = "角色管理", description = "编辑角色")
    public Result<Void> update(@Validated(ValidGroup.Edit.class) @RequestBody RoleDTO dto) {
        roleService.update(dto);
        return Result.ok();
    }

    @Operation(summary = "删除角色", description = "已分配给用户的角色不允许删除")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:remove')")
    @OperLog(module = "角色管理", description = "删除角色")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "查询角色已分配菜单")
    @GetMapping("/{id}/menus")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<List<Long>> getMenuIds(@PathVariable Long id) {
        return Result.ok(roleService.getMenuIds(id));
    }

    @Operation(summary = "给角色分配菜单权限", description = "RBAC 核心:角色-菜单关联")
    @PutMapping("/{id}/menus")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @OperLog(module = "角色管理", description = "分配菜单权限")
    public Result<Void> assignMenus(@PathVariable Long id, @Valid @RequestBody AssignMenuDTO dto) {
        roleService.assignMenus(id, dto.getMenuIds());
        return Result.ok();
    }
}
