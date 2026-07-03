package com.stack.api.pojo;

import lombok.Data;

@Data
public class NotificationCreateVo {
    private String title;
    private String content;
    private String type;
}
