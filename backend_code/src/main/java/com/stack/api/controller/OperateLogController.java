package com.stack.api.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.stack.api.entity.OperateLog;
import com.stack.api.pojo.Result;
import com.stack.api.service.IOperateLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "操作日志")
@RestController
@RequestMapping("/api/log")
public class OperateLogController {

    @Autowired
    private IOperateLogService operateLogService;

    @ApiOperation("日志列表")
    @GetMapping("/list")
    public Result list() {
        QueryWrapper<OperateLog> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        List<OperateLog> logs = operateLogService.list(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (OperateLog l : logs) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", l.getId());
            map.put("userId", l.getUserId());
            map.put("username", l.getUsername());
            map.put("action", l.getAction());
            map.put("module", l.getModule());
            map.put("detail", l.getDetail());
            map.put("ip", l.getIp());
            map.put("createTime", formatTime(l.getCreateTime()));
            result.add(map);
        }
        return Result.data(result);
    }

    private String formatTime(Long timestamp) {
        if (timestamp == null || timestamp == 0) return "";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new java.util.Date(timestamp * 1000));
    }
}
