package com.javapro.common.exception;

import com.javapro.common.result.ErrorCode;
import lombok.Getter;

/**
 * 业务异常:业务代码中主动抛出,由全局异常处理器统一转换为 Result 响应
 */
@Getter
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int code;

    public BusinessException(String msg) {
        super(msg);
        this.code = ErrorCode.INTERNAL_ERROR.getCode();
    }

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMsg());
        this.code = errorCode.getCode();
    }

    public BusinessException(ErrorCode errorCode, String msg) {
        super(msg);
        this.code = errorCode.getCode();
    }
}
