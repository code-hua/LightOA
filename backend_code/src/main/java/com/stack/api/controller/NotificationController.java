package com.stack.api.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.stack.api.entity.Notification;
import com.stack.api.entity.NotificationRead;
import com.stack.api.entity.User;
import com.stack.api.pojo.NotificationCreateVo;
import com.stack.api.pojo.Result;
import com.stack.api.service.INotificationReadService;
import com.stack.api.service.INotificationService;
import com.stack.api.service.IUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Api(tags = "通知公告")
@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Autowired
    private INotificationService notificationService;

    @Autowired
    private INotificationReadService notificationReadService;

    @Autowired
    private IUserService userService;

    @ApiOperation("通知列表")
    @GetMapping("/list")
    public Result list() {
        int userId = StpUtil.getLoginIdAsInt();
        User user = userService.getById(userId);

        // 查询已读记录
        QueryWrapper<NotificationRead> readWrapper = new QueryWrapper<>();
        readWrapper.eq("user_id", userId);
        Set<Integer> readIds = notificationReadService.list(readWrapper)
            .stream().map(NotificationRead::getNotificationId).collect(Collectors.toSet());

        // 查询通知
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        wrapper.and(w -> w
            .eq("type", "system")
            .or()
            .eq("department_id", user.getDepartmentId())
        );
        wrapper.orderByDesc("create_time");
        List<Notification> notifications = notificationService.list(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Notification n : notifications) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", n.getId());
            map.put("title", n.getTitle());
            map.put("content", n.getContent());
            map.put("type", n.getType());
            map.put("publisherId", n.getPublisherId());
            map.put("publisherName", n.getPublisherName());
            map.put("departmentId", n.getDepartmentId());
            map.put("isRead", readIds.contains(n.getId()));
            map.put("createTime", formatTime(n.getCreateTime()));
            result.add(map);
        }
        return Result.data(result);
    }

    @ApiOperation("发布公告")
    @PostMapping("/create")
    public Result create(@RequestBody NotificationCreateVo vo) {
        int userId = StpUtil.getLoginIdAsInt();
        User user = userService.getById(userId);

        Notification notif = new Notification();
        notif.setTitle(vo.getTitle());
        notif.setContent(vo.getContent());
        notif.setType(vo.getType());
        notif.setPublisherId(user.getId());
        notif.setPublisherName(user.getNickname());
        if ("department".equals(vo.getType())) {
            notif.setDepartmentId(user.getDepartmentId());
        }
        notif.setCreateTime(System.currentTimeMillis() / 1000);
        notificationService.save(notif);
        return Result.data(notif);
    }

    @ApiOperation("标记已读")
    @PostMapping("/read")
    public Result markRead(@RequestBody Map<String, Integer> body) {
        int userId = StpUtil.getLoginIdAsInt();
        int notificationId = body.get("id");

        QueryWrapper<NotificationRead> wrapper = new QueryWrapper<>();
        wrapper.eq("notification_id", notificationId).eq("user_id", userId);
        if (notificationReadService.count(wrapper) == 0) {
            NotificationRead read = new NotificationRead();
            read.setNotificationId(notificationId);
            read.setUserId(userId);
            read.setReadTime(System.currentTimeMillis() / 1000);
            notificationReadService.save(read);
        }
        return Result.ok("已标记");
    }

    private String formatTime(Long timestamp) {
        if (timestamp == null || timestamp == 0) return "";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new java.util.Date(timestamp * 1000));
    }
}
