package com.stack.api.exception;


import cn.dev33.satoken.exception.*;
import com.stack.api.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@Order(1)
@Slf4j
@RestControllerAdvice
public class SaTokenExceptionHandler {

    @ExceptionHandler(NotLoginException.class)
    public Result handlerNotLoginException(NotLoginException nle) {
        // 不同异常返回不同状态码
        String message = "";
        switch (nle.getType()) {
            case NotLoginException.NOT_TOKEN:
                message = "未登录";
                break;
            case NotLoginException.INVALID_TOKEN:
                message = "无效的Token";
                break;
            case NotLoginException.TOKEN_TIMEOUT:
                message = "登录信息已过期，请重新登录";
                break;
            case NotLoginException.BE_REPLACED:
                message = "您的账户已在另一台设备上登录，如非本人操作，请立即修改密码";
                break;
            case NotLoginException.KICK_OUT:
                message = "已被系统强制下线";
                break;
            default:
                message = "当前会话未登录";
                break;
        }
        log.warn("用户未登录: {}", message);
        return Result.error(401, message);
    }

    @ExceptionHandler
    public Result handlerNotRoleException(NotRoleException e) {
        log.warn("权限不足-角色: {}", e.getRole());
        return Result.error(403, "无此角色：" + e.getRole());
    }

    @ExceptionHandler
    public Result handlerNotPermissionException(NotPermissionException e) {
        log.warn("权限不足-权限: {}", e.getPermission());
        return Result.error(403, "无此权限：" + e.getPermission());
    }

    @ExceptionHandler
    public Result handlerDisableLoginException(DisableLoginException e) {
        log.warn("账户被封禁: 将在 {} 秒后解封", e.getDisableTime());
        return Result.error(401, "账户被封禁：" + e.getDisableTime() + "秒后解封");
    }

    @ExceptionHandler
    public Result handlerNotSafeException(NotSafeException e) {
        log.warn("二级认证异常: {}", e.getMessage());
        return Result.error(401, "二级认证异常：" + e.getMessage());
    }
}
