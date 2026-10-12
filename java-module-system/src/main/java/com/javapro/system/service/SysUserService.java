package com.javapro.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.javapro.common.constant.Constants;
import com.javapro.common.exception.BusinessException;
import com.javapro.common.result.ErrorCode;
import com.javapro.common.result.PageResult;
import com.javapro.framework.security.SessionManager;
import com.javapro.system.entity.SysDept;
import com.javapro.system.entity.SysUser;
import com.javapro.system.entity.SysUserRole;
import com.javapro.system.mapper.SysDeptMapper;
import com.javapro.system.mapper.SysUserMapper;
import com.javapro.system.mapper.SysUserRoleMapper;
import com.javapro.system.model.dto.UserCreateDTO;
import com.javapro.system.model.dto.UserEditDTO;
import com.javapro.system.model.dto.UserQueryDTO;
import com.javapro.system.model.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 用户管理服务
 */
@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysDeptMapper deptMapper;
    private final PasswordEncoder passwordEncoder;
    private final SessionManager sessionManager;

    public PageResult<UserVO> page(UserQueryDTO query) {
        Page<SysUser> page = userMapper.selectPage(
                Page.of(query.getPageNum(), query.getPageSize()),
                Wrappers.<SysUser>lambdaQuery()
                        .like(StringUtils.hasText(query.getUsername()), SysUser::getUsername, query.getUsername())
                        .eq(StringUtils.hasText(query.getStatus()), SysUser::getStatus, query.getStatus())
                        .eq(query.getDeptId() != null, SysUser::getDeptId, query.getDeptId())
                        .orderByDesc(SysUser::getId));
        Map<Long, String> deptNames = loadDeptNames(page.getRecords());
        List<UserVO> list = page.getRecords().stream()
                .map(user -> toVO(user, deptNames))
                .toList();
        return new PageResult<>(page.getTotal(), list);
    }

    public UserVO getDetail(Long id) {
        return toVO(requireUser(id), loadDeptNames(List.of()));
    }

    public Long create(UserCreateDTO dto) {
        checkUsernameUnique(dto.getUsername(), null);
        SysUser user = new SysUser();
        BeanUtils.copyProperties(dto, user);
        String rawPassword = StringUtils.hasText(dto.getPassword()) ? dto.getPassword() : Constants.DEFAULT_PASSWORD;
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setStatus(StringUtils.hasText(dto.getStatus()) ? dto.getStatus() : Constants.STATUS_NORMAL);
        userMapper.insert(user);
        return user.getId();
    }

    public void update(UserEditDTO dto) {
        SysUser exist = requireUser(dto.getId());
        if (exist.isSuperAdmin() && Constants.STATUS_DISABLED.equals(dto.getStatus())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "内置管理员不允许停用");
        }
        SysUser user = new SysUser();
        BeanUtils.copyProperties(dto, user);
        userMapper.updateById(user);
        // 账号被停用 → 强制下线,即时生效
        if (Constants.STATUS_DISABLED.equals(dto.getStatus())
                && !Constants.STATUS_DISABLED.equals(exist.getStatus())) {
            sessionManager.kickAll(dto.getId());
        }
    }

    public void delete(Long id) {
        SysUser user = requireUser(id);
        if (user.isSuperAdmin()) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "内置管理员不允许删除");
        }
        userMapper.deleteById(id); // 逻辑删除
        userRoleMapper.delete(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, id));
        sessionManager.kickAll(id);
    }

    public void resetPassword(Long id, String rawPassword) {
        requireUser(id);
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(passwordEncoder.encode(rawPassword));
        userMapper.updateById(user);
        // 密码被重置 → 全部会话下线,强制重新登录
        sessionManager.kickAll(id);
    }

    public List<Long> getRoleIds(Long userId) {
        requireUser(userId);
        return userRoleMapper.selectList(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, userId))
                .stream().map(SysUserRole::getRoleId).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        requireUser(userId);
        userRoleMapper.delete(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, userId));
        if (roleIds != null && !roleIds.isEmpty()) {
            roleIds.stream().distinct().forEach(roleId -> {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            });
        }
        // 角色变更后踢下线重登录,保证权限即时生效
        sessionManager.kickAll(userId);
    }

    /** 管理员强制下线指定用户的全部会话,返回踢出的会话数 */
    public long kick(Long userId) {
        SysUser user = requireUser(userId);
        if (user.isSuperAdmin()) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "内置管理员不允许强制下线");
        }
        return sessionManager.kickAll(userId);
    }

    public SysUser getByUsername(String username) {
        return userMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, username).last("limit 1"));
    }

    private SysUser requireUser(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "用户不存在");
        }
        return user;
    }

    private void checkUsernameUnique(String username, Long excludeId) {
        Long count = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, username)
                .ne(excludeId != null, SysUser::getId, excludeId));
        if (count != null && count > 0) {
            throw new BusinessException(ErrorCode.DATA_DUPLICATE, "用户名已存在");
        }
    }

    private Map<Long, String> loadDeptNames(List<SysUser> users) {
        List<Long> deptIds = users.stream()
                .map(SysUser::getDeptId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (deptIds.isEmpty()) {
            return Map.of();
        }
        return deptMapper.selectBatchIds(deptIds).stream()
                .collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName, (a, b) -> a));
    }

    private UserVO toVO(SysUser user, Map<Long, String> deptNames) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        if (user.getDeptId() != null) {
            vo.setDeptName(deptNames.get(user.getDeptId()));
        }
        return vo;
    }
}
