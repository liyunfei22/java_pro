package com.javapro.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.javapro.common.constant.Constants;
import com.javapro.common.exception.BusinessException;
import com.javapro.common.result.ErrorCode;
import com.javapro.common.result.PageResult;
import com.javapro.system.entity.SysRole;
import com.javapro.system.entity.SysRoleMenu;
import com.javapro.system.entity.SysUserRole;
import com.javapro.system.mapper.SysRoleMapper;
import com.javapro.system.mapper.SysRoleMenuMapper;
import com.javapro.system.mapper.SysUserRoleMapper;
import com.javapro.system.model.dto.RoleDTO;
import com.javapro.system.model.dto.RoleQueryDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 角色管理服务
 */
@Service
@RequiredArgsConstructor
public class SysRoleService {

    private static final long BUILTIN_ADMIN_ROLE_ID = 1L;

    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMenuMapper roleMenuMapper;

    public PageResult<SysRole> page(RoleQueryDTO query) {
        Page<SysRole> page = roleMapper.selectPage(
                Page.of(query.getPageNum(), query.getPageSize()),
                Wrappers.<SysRole>lambdaQuery()
                        .like(StringUtils.hasText(query.getRoleName()), SysRole::getRoleName, query.getRoleName())
                        .like(StringUtils.hasText(query.getRoleKey()), SysRole::getRoleKey, query.getRoleKey())
                        .eq(StringUtils.hasText(query.getStatus()), SysRole::getStatus, query.getStatus())
                        .orderByAsc(SysRole::getOrderNum).orderByAsc(SysRole::getId));
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    /** 全部正常状态角色(下拉选择用) */
    public List<SysRole> listOptions() {
        return roleMapper.selectList(Wrappers.<SysRole>lambdaQuery()
                .eq(SysRole::getStatus, Constants.STATUS_NORMAL)
                .orderByAsc(SysRole::getOrderNum));
    }

    /** 查询某用户的角色(登录装载权限、用户管理回显用) */
    public List<SysRole> listByUserId(Long userId) {
        List<Long> roleIds = userRoleMapper.selectList(
                        Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, userId))
                .stream().map(SysUserRole::getRoleId).toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return roleMapper.selectBatchIds(roleIds).stream()
                .filter(role -> Constants.STATUS_NORMAL.equals(role.getStatus()))
                .toList();
    }

    public SysRole getDetail(Long id) {
        return requireRole(id);
    }

    public Long create(RoleDTO dto) {
        checkRoleKeyUnique(dto.getRoleKey(), null);
        SysRole role = new SysRole();
        BeanUtils.copyProperties(dto, role);
        role.setStatus(StringUtils.hasText(dto.getStatus()) ? dto.getStatus() : Constants.STATUS_NORMAL);
        roleMapper.insert(role);
        return role.getId();
    }

    public void update(RoleDTO dto) {
        SysRole exist = requireRole(dto.getId());
        if (exist.getId() == BUILTIN_ADMIN_ROLE_ID
                && !Constants.SUPER_ADMIN_ROLE_KEY.equals(dto.getRoleKey())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "内置超级管理员角色的标识不允许修改");
        }
        checkRoleKeyUnique(dto.getRoleKey(), dto.getId());
        SysRole role = new SysRole();
        BeanUtils.copyProperties(dto, role);
        roleMapper.updateById(role);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        requireRole(id);
        if (id == BUILTIN_ADMIN_ROLE_ID) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "内置超级管理员角色不允许删除");
        }
        Long userCount = userRoleMapper.selectCount(
                Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getRoleId, id));
        if (userCount != null && userCount > 0) {
            throw new BusinessException(ErrorCode.DATA_IN_USE, "角色已分配给用户,请先解除分配");
        }
        roleMapper.deleteById(id);
        roleMenuMapper.delete(Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getRoleId, id));
    }

    public List<Long> getMenuIds(Long roleId) {
        requireRole(roleId);
        return roleMenuMapper.selectList(
                        Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getRoleId, roleId))
                .stream().map(SysRoleMenu::getMenuId).toList();
    }

    /** 给角色分配菜单权限:先清空旧关联,再写入新关联,整体事务 */
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(Long roleId, List<Long> menuIds) {
        requireRole(roleId);
        roleMenuMapper.delete(Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getRoleId, roleId));
        if (menuIds != null && !menuIds.isEmpty()) {
            menuIds.stream().distinct().forEach(menuId -> {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                roleMenuMapper.insert(roleMenu);
            });
        }
    }

    private SysRole requireRole(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "角色不存在");
        }
        return role;
    }

    private void checkRoleKeyUnique(String roleKey, Long excludeId) {
        Long count = roleMapper.selectCount(Wrappers.<SysRole>lambdaQuery()
                .eq(SysRole::getRoleKey, roleKey)
                .ne(excludeId != null, SysRole::getId, excludeId));
        if (count != null && count > 0) {
            throw new BusinessException(ErrorCode.DATA_DUPLICATE, "角色标识已存在");
        }
    }
}
