package com.stack.api.pojo;

import lombok.Data;

@Data
public class ApprovalCreateVo {
    private String type;
    private String typeName;
    private Object content;
    private Integer approverId;
    private String[] ccList;
}
