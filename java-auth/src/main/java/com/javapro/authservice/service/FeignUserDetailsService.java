package com.javapro.authservice.service;

import com.javapro.api.dto.UserAuthInfoDTO;
import com.javapro.api.feign.SystemUserClient;
import com.javapro.common.constant.Constants;
import com.javapro.common.exception.BusinessException;
import com.javapro.common.result.ErrorCode;
import com.javapro.common.result.Result;
import com.javapro.framework.security.LoginUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Feign 版用户装载器:认证服务不直连数据库,用户/角色/权限经服务调用向系统服务获取。
 * <p>与单体模式(系统模块直查 DB)实现同一接口,认证流程零改动 —— 这是"面向接口
 * + 依赖注入"让业务逻辑与数据来源解耦的直接收益。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeignUserDetailsService implements UserDetailsService {

    private final SystemUserClient systemUserClient;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Result<UserAuthInfoDTO> result = systemUserClient.getUserAuthInfo(username);
        if (result == null || result.getData() == null) {
            // 降级返回或账号不存在都按"账号不存在"处理,统一由上层转为"用户名或密码错误"
            if (result != null && !result.isSuccess()) {
                log.warn("调用系统服务获取用户信息失败: {}", result.getMsg());
            }
            throw new UsernameNotFoundException("账号不存在");
        }
        UserAuthInfoDTO info = result.getData();
        if (Constants.STATUS_DISABLED.equals(info.getStatus())) {
            throw new DisabledException("账号已停用,请联系管理员");
        }

        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(info.getUserId());
        loginUser.setUsername(info.getUsername());
        loginUser.setPassword(info.getPassword());
        loginUser.setNickname(info.getNickname());
        loginUser.setDeptId(info.getDeptId());
        loginUser.setAdmin(info.isAdmin());
        loginUser.setRoleKeys(info.getRoleKeys());
        loginUser.setPermissions(info.getPermissions());
        return loginUser;
    }
}
