package com.stack.api.exception;

import com.stack.api.constant.ResultCode;

/**
 * 基础异常类
 */
public class BaseExceptionHandler extends RuntimeException {
    private ResultCode resultCode;

    public BaseExceptionHandler() {
    }


    public BaseExceptionHandler(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.resultCode = resultCode;
    }

    public BaseExceptionHandler(String message) {
        super(message);
    }

    public ResultCode getResultCode() {
        return resultCode;
    }
}
