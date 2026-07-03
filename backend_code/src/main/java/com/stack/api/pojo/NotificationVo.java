package com.stack.api.pojo;

import lombok.Data;

@Data
public class NotificationVo {
    private Integer id;
    private String title;
    private String content;
    private String type;
    private Integer publisherId;
    private String publisherName;
    private Integer departmentId;
    private Boolean isRead;
    private String createTime;
}
