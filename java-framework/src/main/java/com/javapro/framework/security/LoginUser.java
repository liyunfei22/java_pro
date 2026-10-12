package com.javapro.framework.security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 登录用户身份模型。
 * <p>同时实现 UserDetails 供 Spring Security 认证流程使用;
 * 登录成功后以 JSON 形式存入 Redis 作为会话(见 SessionManager),
 * 因此敏感字段与运行时计算的属性都标注了 @JsonIgnore。</p>
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginUser implements UserDetails, CredentialsContainer {

    private static final long serialVersionUID = 1L;

    private Long userId;

    private String username;

    /** 仅认证过程中使用,进入会话前会被擦除,且不参与 JSON 序列化 */
    @JsonIgnore
    private String password;

    private String nickname;

    private Long deptId;

    /** 是否超级管理员:加载权限时直接持有全部权限标识 */
    private boolean admin;

    private List<String> roleKeys = new ArrayList<>();

    /** 权限标识集合,如 system:user:list */
    private List<String> permissions = new ArrayList<>();

    /** 当前会话 ID(即 Redis 中的 uuid),由认证过滤器回填,不持久化 */
    @JsonIgnore
    private transient String sessionId;

    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return permissions.stream().map(SimpleGrantedAuthority::new).toList();
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isEnabled() {
        return true;
    }

    @Override
    public void eraseCredentials() {
        this.password = null;
    }
}
