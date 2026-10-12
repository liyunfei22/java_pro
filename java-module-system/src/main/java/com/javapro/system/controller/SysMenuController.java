package com.javapro.system.controller;

import com.javapro.common.annotation.OperLog;
import com.javapro.common.annotation.RepeatSubmit;
import com.javapro.common.result.Result;
import com.javapro.common.validation.ValidGroup;
import com.javapro.framework.security.LoginUser;
import com.javapro.framework.security.SecurityUtils;
import com.javapro.system.entity.SysMenu;
import com.javapro.system.model.dto.MenuDTO;
import com.javapro.system.model.vo.MenuTreeVO;
import com.javapro.system.service.SysMenuService;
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
 * 菜单管理接口
 */
@Tag(name = "菜单管理")
@RestController
@RequestMapping("/system/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService menuService;

    @Operation(summary = "菜单列表(平铺)", description = "管理端树表数据源")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:menu:list')")
    public Result<List<SysMenu>> list() {
        return Result.ok(menuService.list());
    }

    @Operation(summary = "菜单树", description = "角色授权树的完整版本")
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:menu:list')")
    public Result<List<MenuTreeVO>> tree() {
        return Result.ok(menuService.tree());
    }

    @Operation(summary = "当前用户路由菜单", description = "按当前用户权限返回可见菜单树(登录即可访问)")
    @GetMapping("/routers")
    public Result<List<MenuTreeVO>> routers() {
        LoginUser user = SecurityUtils.getLoginUser();
        return Result.ok(menuService.buildRouters(user));
    }

    @Operation(summary = "菜单详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:menu:query')")
    public Result<SysMenu> getDetail(@PathVariable Long id) {
        return Result.ok(menuService.getDetail(id));
    }

    @Operation(summary = "新增菜单/权限")
    @PostMapping
    @PreAuthorize("hasAuthority('system:menu:add')")
    @RepeatSubmit
    @OperLog(module = "菜单管理", description = "新增菜单")
    public Result<Long> create(@Validated(ValidGroup.Create.class) @RequestBody MenuDTO dto) {
        return Result.ok(menuService.create(dto));
    }

    @Operation(summary = "编辑菜单/权限")
    @PutMapping
    @PreAuthorize("hasAuthority('system:menu:edit')")
    @RepeatSubmit
    @OperLog(module = "菜单管理", description = "编辑菜单")
    public Result<Void> update(@Validated(ValidGroup.Edit.class) @RequestBody MenuDTO dto) {
        menuService.update(dto);
        return Result.ok();
    }

    @Operation(summary = "删除菜单", description = "存在下级菜单时不允许删除")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:menu:remove')")
    @OperLog(module = "菜单管理", description = "删除菜单")
    public Result<Void> delete(@PathVariable Long id) {
        menuService.delete(id);
        return Result.ok();
    }
}
