package com.javapro.common.result;

import lombok.Getter;

/**
 * 全局错误码定义。
 * <p>分段约定:200 成功;401/403/404/405/500 与 HTTP 语义对齐;50xxxx 为业务错误码。</p>
 */
@Getter
public enum ErrorCode {

    SUCCESS(200, "操作成功"),

    /* ---------- 通用错误 ---------- */
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "认证失败,请重新登录"),
    TOKEN_INVALID(401, "令牌无效或已过期,请重新登录"),
    FORBIDDEN(403, "没有相关操作权限"),
    NOT_FOUND(404, "请求地址不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    INTERNAL_ERROR(500, "系统繁忙,请稍后再试"),

    /* ---------- 认证相关 5001xx ---------- */
    ACCOUNT_PASSWORD_ERROR(500100, "用户名或密码错误"),
    ACCOUNT_DISABLED(500101, "账号已停用,请联系管理员"),
    ACCOUNT_NOT_EXIST(500102, "账号不存在"),
    CAPTCHA_ERROR(500103, "验证码错误或已过期"),

    /* ---------- 文件相关 5004xx ---------- */
    FILE_SERVICE_DISABLED(500401, "文件服务未启用"),
    FILE_TYPE_NOT_ALLOWED(500402, "不支持的文件类型"),
    FILE_TOO_LARGE(500403, "文件大小超出限制"),
    FILE_UPLOAD_FAILED(500404, "文件上传失败"),

    /* ---------- 数据相关 5002xx ---------- */
    DATA_NOT_FOUND(500201, "数据不存在"),
    DATA_DUPLICATE(500202, "数据已存在"),
    DATA_IN_USE(500203, "数据被引用,无法删除"),

    /* ---------- 业务相关 5003xx ---------- */
    REPEAT_SUBMIT(500301, "请勿重复提交,请稍后再试");

    private final int code;
    private final String msg;

    ErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
