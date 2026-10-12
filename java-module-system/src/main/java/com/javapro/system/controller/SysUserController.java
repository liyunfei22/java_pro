package com.javapro.system.controller;

import com.javapro.common.annotation.OperLog;
import com.javapro.common.annotation.RepeatSubmit;
import com.javapro.common.result.PageResult;
import com.javapro.common.result.Result;
import com.javapro.system.model.dto.AssignRoleDTO;
import com.javapro.system.model.dto.ResetPwdDTO;
import com.javapro.system.model.dto.UserCreateDTO;
import com.javapro.system.model.dto.UserEditDTO;
import com.javapro.system.model.dto.UserQueryDTO;
import com.javapro.system.model.vo.UserVO;
import com.javapro.system.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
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
 * 用户管理接口
 */
@Tag(name = "用户管理")
@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService userService;

    @Operation(summary = "用户分页列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:user:list')")
    public Result<PageResult<UserVO>> page(@Valid UserQueryDTO query) {
        return Result.ok(userService.page(query));
    }

    @Operation(summary = "用户详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:query')")
    public Result<UserVO> getDetail(@PathVariable Long id) {
        return Result.ok(userService.getDetail(id));
    }

    @Operation(summary = "新增用户", description = "不填密码时默认 123456")
    @PostMapping
    @PreAuthorize("hasAuthority('system:user:add')")
    @RepeatSubmit
    @OperLog(module = "用户管理", description = "新增用户")
    public Result<Long> create(@Valid @RequestBody UserCreateDTO dto) {
        return Result.ok(userService.create(dto));
    }

    @Operation(summary = "编辑用户", description = "不允许修改用户名与密码")
    @PutMapping
    @PreAuthorize("hasAuthority('system:user:edit')")
    @RepeatSubmit
    @OperLog(module = "用户管理", description = "编辑用户")
    public Result<Void> update(@Valid @RequestBody UserEditDTO dto) {
        userService.update(dto);
        return Result.ok();
    }

    @Operation(summary = "删除用户", description = "逻辑删除,同时清理角色关联并强制下线")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:remove')")
    @OperLog(module = "用户管理", description = "删除用户")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "重置用户密码", description = "重置后该用户全部会话下线")
    @PutMapping("/{id}/password")
    @PreAuthorize("hasAuthority('system:user:resetPwd')")
    @OperLog(module = "用户管理", description = "重置密码")
    public Result<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPwdDTO dto) {
        userService.resetPassword(id, dto.getPassword());
        return Result.ok();
    }

    @Operation(summary = "查询用户已分配角色")
    @GetMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('system:user:query')")
    public Result<List<Long>> getRoleIds(@PathVariable Long id) {
        return Result.ok(userService.getRoleIds(id));
    }

    @Operation(summary = "给用户分配角色", description = "分配后强制下线,重新登录生效")
    @PutMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @OperLog(module = "用户管理", description = "分配角色")
    public Result<Void> assignRoles(@PathVariable Long id, @Valid @RequestBody AssignRoleDTO dto) {
        userService.assignRoles(id, dto.getRoleIds());
        return Result.ok();
    }

    @Operation(summary = "强制下线用户", description = "踢掉该用户全部登录会话,返回踢出会话数")
    @DeleteMapping("/{id}/sessions")
    @PreAuthorize("hasAuthority('system:user:kick')")
    @OperLog(module = "用户管理", description = "强制下线")
    public Result<Long> kick(@PathVariable Long id) {
        return Result.ok(userService.kick(id));
    }
}
