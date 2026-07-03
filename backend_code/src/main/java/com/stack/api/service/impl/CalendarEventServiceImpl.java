package com.stack.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stack.api.entity.CalendarEvent;
import com.stack.api.mapper.CalendarEventMapper;
import com.stack.api.service.ICalendarEventService;
import org.springframework.stereotype.Service;

@Service
public class CalendarEventServiceImpl extends ServiceImpl<CalendarEventMapper, CalendarEvent> implements ICalendarEventService {
}
