package com.javapro.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.javapro.common.constant.Constants;
import com.javapro.framework.security.LoginUser;
import com.javapro.system.entity.SysMenu;
import com.javapro.system.entity.SysRole;
import com.javapro.system.entity.SysUser;
import com.javapro.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Spring Security 用户装载器:认证时按用户名查询用户 + 角色 + 权限,组装 LoginUser。
 * <p>超级管理员(admin 角色)直接装载全部权限标识,新增菜单无需重新授权。</p>
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper userMapper;
    private final SysRoleService roleService;
    private final SysMenuService menuService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, username)
                .last("limit 1"));
        if (user == null) {
            throw new UsernameNotFoundException("账号不存在");
        }
        if (Constants.STATUS_DISABLED.equals(user.getStatus())) {
            throw new DisabledException("账号已停用,请联系管理员");
        }

        List<SysRole> roles = roleService.listByUserId(user.getId());
        boolean isAdmin = roles.stream()
                .anyMatch(role -> Constants.SUPER_ADMIN_ROLE_KEY.equals(role.getRoleKey()));

        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getId());
        loginUser.setUsername(user.getUsername());
        // 留给 DaoAuthenticationProvider 做 BCrypt 比对,认证通过后会被擦除
        loginUser.setPassword(user.getPassword());
        loginUser.setNickname(user.getNickname());
        loginUser.setDeptId(user.getDeptId());
        loginUser.setAdmin(isAdmin);
        loginUser.setRoleKeys(roles.stream().map(SysRole::getRoleKey).toList());
        loginUser.setPermissions(loadPermissions(user.getId(), isAdmin));
        return loginUser;
    }

    private List<String> loadPermissions(Long userId, boolean isAdmin) {
        List<SysMenu> menus = isAdmin
                ? menuService.listEnabledAll()
                : menuService.listByUserId(userId);
        return menus.stream()
                .map(SysMenu::getPerms)
                .filter(perms -> perms != null && !perms.isBlank())
                .distinct()
                .toList();
    }
}
