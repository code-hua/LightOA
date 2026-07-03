package com.stack.api.pojo;

import lombok.Data;

@Data
public class UserVo {
    private Integer id;
    private String username;
    private String name;
    private String email;
    private String phone;
    private String avatar;
    private Integer departmentId;
    private String departmentName;
    private String position;
    private String role;
}
