package com.javapro.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.javapro.common.constant.Constants;
import com.javapro.common.exception.BusinessException;
import com.javapro.common.result.ErrorCode;
import com.javapro.framework.security.LoginUser;
import com.javapro.system.entity.SysMenu;
import com.javapro.system.entity.SysRoleMenu;
import com.javapro.system.entity.SysUserRole;
import com.javapro.system.mapper.SysMenuMapper;
import com.javapro.system.mapper.SysRoleMenuMapper;
import com.javapro.system.mapper.SysUserRoleMapper;
import com.javapro.system.model.dto.MenuDTO;
import com.javapro.system.model.vo.MenuTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 菜单权限服务:RBAC 的权限来源,负责菜单树构建与用户权限装载
 */
@Service
@RequiredArgsConstructor
public class SysMenuService {

    private static final String TYPE_DIR = "M";
    private static final String TYPE_MENU = "C";
    private static final String TYPE_BUTTON = "F";

    private final SysMenuMapper menuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMenuMapper roleMenuMapper;

    /** 全部菜单(管理列表,含停用) */
    public List<SysMenu> list() {
        return menuMapper.selectList(Wrappers.<SysMenu>lambdaQuery()
                .orderByAsc(SysMenu::getParentId).orderByAsc(SysMenu::getOrderNum));
    }

    /** 全部菜单树(角色授权树 / 菜单管理树) */
    public List<MenuTreeVO> tree() {
        return buildTree(list());
    }

    /** 全部正常状态菜单(超管装载权限用) */
    public List<SysMenu> listEnabledAll() {
        return menuMapper.selectList(Wrappers.<SysMenu>lambdaQuery()
                .eq(SysMenu::getStatus, Constants.STATUS_NORMAL));
    }

    /** 普通用户的可见菜单:用户 → 角色 → 菜单 */
    public List<SysMenu> listByUserId(Long userId) {
        List<Long> roleIds = userRoleMapper.selectList(
                        Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, userId))
                .stream().map(SysUserRole::getRoleId).toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }
        List<Long> menuIds = roleMenuMapper.selectList(
                        Wrappers.<SysRoleMenu>lambdaQuery().in(SysRoleMenu::getRoleId, roleIds))
                .stream().map(SysRoleMenu::getMenuId).distinct().toList();
        if (menuIds.isEmpty()) {
            return List.of();
        }
        return menuMapper.selectBatchIds(menuIds).stream()
                .filter(menu -> Constants.STATUS_NORMAL.equals(menu.getStatus()))
                .toList();
    }

    /** 当前用户的路由菜单树(目录+页面,不含按钮),前端动态路由数据源 */
    public List<MenuTreeVO> buildRouters(LoginUser user) {
        List<SysMenu> menus = user.isAdmin() ? listEnabledAll() : listByUserId(user.getUserId());
        List<SysMenu> visible = menus.stream()
                .filter(menu -> !TYPE_BUTTON.equals(menu.getMenuType()))
                .toList();
        return buildTree(visible);
    }

    public SysMenu getDetail(Long id) {
        return requireMenu(id);
    }

    public Long create(MenuDTO dto) {
        checkParent(dto.getParentId());
        SysMenu menu = new SysMenu();
        BeanUtils.copyProperties(dto, menu);
        menu.setVisible(StringUtils.hasText(dto.getVisible()) ? dto.getVisible() : Constants.STATUS_NORMAL);
        menu.setStatus(StringUtils.hasText(dto.getStatus()) ? dto.getStatus() : Constants.STATUS_NORMAL);
        menuMapper.insert(menu);
        return menu.getId();
    }

    public void update(MenuDTO dto) {
        requireMenu(dto.getId());
        if (dto.getParentId().equals(dto.getId())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "上级菜单不能选择自己");
        }
        checkParent(dto.getParentId());
        SysMenu menu = new SysMenu();
        BeanUtils.copyProperties(dto, menu);
        menuMapper.updateById(menu);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        requireMenu(id);
        Long childCount = menuMapper.selectCount(
                Wrappers.<SysMenu>lambdaQuery().eq(SysMenu::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw new BusinessException(ErrorCode.DATA_IN_USE, "存在下级菜单,不允许删除");
        }
        menuMapper.deleteById(id);
        roleMenuMapper.delete(Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getMenuId, id));
    }

    private SysMenu requireMenu(Long id) {
        SysMenu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "菜单不存在");
        }
        return menu;
    }

    private void checkParent(Long parentId) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        requireMenu(parentId);
    }

    /**
     * 内存建树:按 parentId 分组后从根节点(parentId=0)递归挂载
     */
    private List<MenuTreeVO> buildTree(List<SysMenu> menus) {
        List<MenuTreeVO> all = menus.stream().map(menu -> {
            MenuTreeVO vo = new MenuTreeVO();
            BeanUtils.copyProperties(menu, vo);
            return vo;
        }).toList();
        Map<Long, List<MenuTreeVO>> childrenMap = all.stream()
                .filter(vo -> vo.getParentId() != null && vo.getParentId() != 0L)
                .collect(Collectors.groupingBy(MenuTreeVO::getParentId));
        all.forEach(vo -> vo.setChildren(childrenMap.getOrDefault(vo.getId(), List.of())));
        return all.stream()
                .filter(vo -> vo.getParentId() == null || vo.getParentId() == 0L)
                .sorted(Comparator.comparing(MenuTreeVO::getOrderNum, Comparator.nullsLast(Integer::compareTo)))
                .toList();
    }
}
