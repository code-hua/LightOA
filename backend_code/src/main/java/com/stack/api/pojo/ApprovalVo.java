package com.stack.api.pojo;

import lombok.Data;

@Data
public class ApprovalVo {
    private Integer id;
    private String type;
    private String typeName;
    private Integer applicantId;
    private String applicantName;
    private String departmentName;
    private Object content;
    private String status;
    private Integer approverId;
    private String approverName;
    private String approvalComment;
    private String[] ccList;
    private String createTime;
    private String updateTime;
}
