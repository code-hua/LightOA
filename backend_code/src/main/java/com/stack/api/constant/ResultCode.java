package com.stack.api.constant;


/**
 * 返回状态码
 **/
public enum ResultCode {

    /*成功状态吗*/
    SUCCESS(200, "成功"),
    CREATE_SUCCESS(200, "添加成功"),
    SUCCESS_LOGIN(400, "用户名或者密码错误"),

    /*参数错误：1001-1999*/
    SYS_MYSQL_CREATE_ERROR(1001, "数据插入失败"),
    SYS_MYSQL_DELETE_ERROR(1002, "删除失败"),
    SYS_MYSQL_UPDATE_ERROR(1003, "更新失败"),
    SYS_MYSQL_ID_ERROR(1004, "id不存在"),


    /*用户错误：2001-2999*/
    USER_NOT_LOGGED_IN(2001, "用户未登录，请登录后重试"),
    USER_LOGIN_ERROR(2002, "账号不存在或密码错误"),

    USER_HAS_EXISTED(2999, "系统错误");


    private final Integer code;
    private final String message;


    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }


}

