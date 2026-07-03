package com.stack.api.exception;


import com.stack.api.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoHandlerFoundException.class)
    public Result handleNoHandlerFoundException(NoHandlerFoundException e) {
        log.warn("请求不存在: {} {}", e.getHttpMethod(), e.getRequestURL());
        return Result.error(404, "请求地址不存在：" + e.getRequestURL());
    }

    // 4. 405 异常
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result handle405(HttpRequestMethodNotSupportedException e) {
        return Result.error(405, "方法不支持");
    }

    // 1. 处理自定义业务异常
    @ExceptionHandler(BaseExceptionHandler.class)
    public Result handleBusinessException(BaseExceptionHandler e) {
        log.warn("业务异常: {}", e.getMessage(), e);
        return Result.error(e.getMessage());
    }

    // 2. 处理参数校验异常（@Validated on @RequestBody）
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.warn("参数校验异常: {}", e.getMessage());
        List<ObjectError> errors = e.getBindingResult().getAllErrors();
        String message = errors.isEmpty() ? "参数校验失败" : errors.get(0).getDefaultMessage();
        return Result.error(400, message);
    }

    // 3. 处理表单绑定异常（@Validated on @ModelAttribute）
    @ExceptionHandler(BindException.class)
    public Result handleBindException(BindException e) {
        log.warn("表单绑定异常: {}", e.getMessage());
        List<ObjectError> errors = e.getAllErrors();
        String message = errors.isEmpty() ? "参数绑定失败" : errors.get(0).getDefaultMessage();
        return Result.error(400, message);
    }

    // 4. 处理 JSON 解析异常
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        log.warn("JSON解析失败: {}", e.getMessage());
        return Result.error(400, "请求数据格式错误");
    }

    // 5. 处理文件上传异常
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e) {
        log.error("文件上传过大: {}", e.getMessage(), e);
        return Result.error(400, "文件大小超过限制");
    }

    // 6. 空指针异常（建议尽量避免，应定位修复）
    @ExceptionHandler(NullPointerException.class)
    public Result handleNullPointerException(NullPointerException e) {
        log.error("空指针异常: ", e);
        return Result.error(500, "服务器内部错误: "+e.getMessage());
    }

    // 7. 兜底异常处理器（最后防线）
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        log.error("系统异常: ", e);
        return Result.error(500, "服务器内部错误: "+e.getMessage());
    }
}