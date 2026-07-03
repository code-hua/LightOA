package com.stack.api.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.stack.api.entity.CalendarEvent;
import com.stack.api.entity.User;
import com.stack.api.pojo.CalendarEventVo;
import com.stack.api.pojo.Result;
import com.stack.api.service.ICalendarEventService;
import com.stack.api.service.IUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "日程管理")
@RestController
@RequestMapping("/api/calendar")
public class CalendarEventController {

    @Autowired
    private ICalendarEventService calendarEventService;

    @Autowired
    private IUserService userService;

    @ApiOperation("日程列表")
    @GetMapping("/list")
    public Result list() {
        int userId = StpUtil.getLoginIdAsInt();
        User user = userService.getById(userId);

        QueryWrapper<CalendarEvent> wrapper = new QueryWrapper<>();
        wrapper.and(w -> w
            .eq("is_public", 1)
            .or()
            .eq("creator_id", userId)
            .or()
            .eq("department_id", user.getDepartmentId())
        );
        wrapper.orderByAsc("start_time");
        List<CalendarEvent> events = calendarEventService.list(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (CalendarEvent e : events) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", e.getId());
            map.put("title", e.getTitle());
            map.put("startTime", e.getStartTime());
            map.put("endTime", e.getEndTime());
            map.put("location", e.getLocation());
            map.put("remark", e.getRemark());
            map.put("creatorId", e.getCreatorId());
            map.put("creatorName", e.getCreatorName());
            map.put("isPublic", e.getIsPublic() == 1);
            map.put("departmentId", e.getDepartmentId());
            result.add(map);
        }
        return Result.data(result);
    }

    @ApiOperation("新建日程")
    @PostMapping("/create")
    public Result create(@RequestBody CalendarEventVo vo) {
        int userId = StpUtil.getLoginIdAsInt();
        User user = userService.getById(userId);

        CalendarEvent event = new CalendarEvent();
        event.setTitle(vo.getTitle());
        event.setStartTime(vo.getStartTime());
        event.setEndTime(vo.getEndTime());
        event.setLocation(vo.getLocation() != null ? vo.getLocation() : "");
        event.setRemark(vo.getRemark() != null ? vo.getRemark() : "");
        event.setCreatorId(user.getId());
        event.setCreatorName(user.getNickname());
        event.setIsPublic(Boolean.TRUE.equals(vo.getIsPublic()) ? 1 : 0);
        event.setDepartmentId(vo.getDepartmentId() != null ? vo.getDepartmentId() : user.getDepartmentId());
        event.setCreateTime(System.currentTimeMillis() / 1000);
        calendarEventService.save(event);
        return Result.data(event);
    }

    @ApiOperation("删除日程")
    @PostMapping("/delete")
    public Result delete(@RequestBody Map<String, Integer> body) {
        calendarEventService.removeById(body.get("id"));
        return Result.ok("删除成功");
    }
}
