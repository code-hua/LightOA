package com.stack.api.pojo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class UserVo {

    @NotNull(message = "账号不能为空")
    private String username;

    @NotNull(message = "密码不能为空")
    private String password;

}
