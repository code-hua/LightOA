package com.stack.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("oa_calendar_event")
public class CalendarEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String title;

    private String startTime;

    private String endTime;

    private String location;

    private String remark;

    private Integer creatorId;

    private String creatorName;

    private Integer isPublic;

    private Integer departmentId;

    private Long createTime;
}
