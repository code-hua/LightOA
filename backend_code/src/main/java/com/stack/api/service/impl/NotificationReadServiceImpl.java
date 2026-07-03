package com.stack.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stack.api.entity.NotificationRead;
import com.stack.api.mapper.NotificationReadMapper;
import com.stack.api.service.INotificationReadService;
import org.springframework.stereotype.Service;

@Service
public class NotificationReadServiceImpl extends ServiceImpl<NotificationReadMapper, NotificationRead> implements INotificationReadService {
}
