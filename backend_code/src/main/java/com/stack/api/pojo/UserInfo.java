package com.stack.api.pojo;

import lombok.Data;

@Data
public class UserInfo {
    private Integer id;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private Integer departmentId;
    private String departmentName;
    private String position;
    private String role;
    private String token;
}
