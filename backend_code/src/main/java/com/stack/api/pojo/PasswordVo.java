package com.stack.api.pojo;

import lombok.Data;

@Data
public class PasswordVo {
    private String oldPassword;
    private String newPassword;
}
