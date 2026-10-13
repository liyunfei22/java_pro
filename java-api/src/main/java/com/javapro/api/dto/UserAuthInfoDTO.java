package com.javapro.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户认证信息 DTO:认证服务通过 Feign 从系统服务获取,用于装配 LoginUser
 */
@Data
public class UserAuthInfoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;

    private String username;

    /** BCrypt 密文,仅内部接口传输,绝不返回给前端 */
    private String password;

    private String nickname;

    private Long deptId;

    /** 0 正常 1 停用 */
    private String status;

    private boolean admin;

    private List<String> roleKeys = new ArrayList<>();

    private List<String> permissions = new ArrayList<>();
}
