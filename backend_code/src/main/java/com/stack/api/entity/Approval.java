package com.stack.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("oa_approval")
public class Approval implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String type;

    private String typeName;

    private Integer applicantId;

    private String applicantName;

    private String departmentName;

    private String content;

    private String status;

    private Integer approverId;

    private String approverName;

    private String approvalComment;

    private String ccList;

    private Long createTime;

    private Long updateTime;
}
