package com.stack.api.pojo;

import lombok.Data;

@Data
public class DepartmentVo {
    private Integer id;
    private String name;
    private Integer parentId;
    private Integer managerId;
}
