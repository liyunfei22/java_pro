package com.javapro.system.service;

import com.javapro.common.exception.BusinessException;
import com.javapro.framework.security.SessionManager;
import com.javapro.system.entity.SysUser;
import com.javapro.system.mapper.SysDeptMapper;
import com.javapro.system.mapper.SysUserMapper;
import com.javapro.system.mapper.SysUserRoleMapper;
import com.javapro.system.model.dto.UserCreateDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 用户服务单元测试:Mapper/SessionManager 全部 Mock,验证业务规则
 */
@ExtendWith(MockitoExtension.class)
class SysUserServiceTest {

    @Mock
    private SysUserMapper userMapper;
    @Mock
    private SysUserRoleMapper userRoleMapper;
    @Mock
    private SysDeptMapper deptMapper;
    @Mock
    private SessionManager sessionManager;

    /** @Spy:真实 BCrypt 实例参与 @InjectMocks 构造注入,便于验证加密结果 */
    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @InjectMocks
    private SysUserService userService;

    @Test
    @DisplayName("用户名重复时创建被拒绝")
    void createRejectedWhenUsernameDuplicated() {
        when(userMapper.selectCount(any())).thenReturn(1L);
        UserCreateDTO dto = new UserCreateDTO();
        dto.setUsername("admin");
        dto.setNickname("重复用户");

        BusinessException e = assertThrows(BusinessException.class, () -> userService.create(dto));
        assertEquals(500202, e.getCode());
        verify(userMapper, never()).insert(any(SysUser.class));
    }

    @Test
    @DisplayName("创建用户:未填密码时默认 123456 并 BCrypt 加密落库")
    void createEncodesDefaultPassword() {
        when(userMapper.selectCount(any())).thenReturn(0L);

        UserCreateDTO dto = new UserCreateDTO();
        dto.setUsername("newuser");
        dto.setNickname("新用户");
        userService.create(dto);

        ArgumentCaptor<SysUser> captor = ArgumentCaptor.forClass(SysUser.class);
        verify(userMapper).insert(captor.capture());
        SysUser saved = captor.getValue();
        assertEquals("newuser", saved.getUsername());
        assertTrue(passwordEncoder.matches("123456", saved.getPassword()), "默认密码应被 BCrypt 加密");
    }

    @Test
    @DisplayName("内置管理员(userId=1)不允许删除")
    void deleteSuperAdminForbidden() {
        SysUser admin = new SysUser();
        admin.setId(1L);
        admin.setUsername("admin");
        when(userMapper.selectById(1L)).thenReturn(admin);

        BusinessException e = assertThrows(BusinessException.class, () -> userService.delete(1L));
        assertEquals(403, e.getCode());
        verify(userMapper, never()).deleteById(1L);
    }
}
