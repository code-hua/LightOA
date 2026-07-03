package com.stack.api.pojo;

import lombok.Data;

@Data
public class CalendarEventVo {
    private Integer id;
    private String title;
    private String startTime;
    private String endTime;
    private String location;
    private String remark;
    private Integer creatorId;
    private String creatorName;
    private Boolean isPublic;
    private Integer departmentId;
}
