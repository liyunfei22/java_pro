package com.javapro.systemservice.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.javapro.api.dto.UserAuthInfoDTO;
import com.javapro.common.constant.Constants;
import com.javapro.common.result.Result;
import com.javapro.system.entity.SysMenu;
import com.javapro.system.entity.SysRole;
import com.javapro.system.entity.SysUser;
import com.javapro.system.mapper.SysUserMapper;
import com.javapro.system.service.SysMenuService;
import com.javapro.system.service.SysRoleService;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 内部用户信息接口:仅供认证服务经 Feign 调用。
 * 由 InnerTokenFilter 校验 X-Inner-Token 请求头;网关不转发内部路径。
 */
@Hidden
@RestController
@RequestMapping("/inner/user")
@RequiredArgsConstructor
public class InnerUserController {

    private final SysUserMapper userMapper;
    private final SysRoleService roleService;
    private final SysMenuService menuService;

    /**
     * 按用户名返回认证所需信息(密码密文、角色、权限),账号不存在时 data 为 null
     */
    @GetMapping("/auth-info")
    public Result<UserAuthInfoDTO> getUserAuthInfo(@RequestParam("username") String username) {
        SysUser user = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, username).last("limit 1"));
        if (user == null) {
            return Result.ok(null);
        }

        List<SysRole> roles = roleService.listByUserId(user.getId());
        boolean isAdmin = roles.stream()
                .anyMatch(role -> Constants.SUPER_ADMIN_ROLE_KEY.equals(role.getRoleKey()));
        List<SysMenu> menus = isAdmin ? menuService.listEnabledAll() : menuService.listByUserId(user.getId());

        UserAuthInfoDTO info = new UserAuthInfoDTO();
        info.setUserId(user.getId());
        info.setUsername(user.getUsername());
        info.setPassword(user.getPassword());
        info.setNickname(user.getNickname());
        info.setDeptId(user.getDeptId());
        info.setStatus(user.getStatus());
        info.setAdmin(isAdmin);
        info.setRoleKeys(roles.stream().map(SysRole::getRoleKey).toList());
        info.setPermissions(menus.stream()
                .map(SysMenu::getPerms)
                .filter(perms -> perms != null && !perms.isBlank())
                .distinct()
                .toList());
        return Result.ok(info);
    }
}
