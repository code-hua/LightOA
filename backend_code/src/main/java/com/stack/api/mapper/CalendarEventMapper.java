package com.stack.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.stack.api.entity.CalendarEvent;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CalendarEventMapper extends BaseMapper<CalendarEvent> {
}
