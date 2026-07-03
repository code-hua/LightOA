package com.stack.api.controller;

import com.stack.api.entity.Department;
import com.stack.api.pojo.Result;
import com.stack.api.service.IDepartmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "部门管理")
@RestController
@RequestMapping("/api/department")
public class DepartmentController {

    @Autowired
    private IDepartmentService departmentService;

    @ApiOperation("部门列表")
    @GetMapping("/list")
    public Result list() {
        List<Department> depts = departmentService.list();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Department d : depts) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", d.getId());
            map.put("name", d.getName());
            map.put("parentId", d.getParentId());
            map.put("managerId", d.getManagerId());
            result.add(map);
        }
        return Result.data(result);
    }

    @ApiOperation("新增部门")
    @PostMapping("/add")
    public Result add(@RequestBody Department dept) {
        dept.setCreateTime(System.currentTimeMillis() / 1000);
        dept.setUpdateTime(System.currentTimeMillis() / 1000);
        departmentService.save(dept);
        return Result.ok("添加成功");
    }

    @ApiOperation("编辑部门")
    @PostMapping("/update")
    public Result update(@RequestBody Department dept) {
        dept.setUpdateTime(System.currentTimeMillis() / 1000);
        departmentService.updateById(dept);
        return Result.ok("更新成功");
    }

    @ApiOperation("删除部门")
    @PostMapping("/delete")
    public Result delete(@RequestBody Map<String, Integer> body) {
        departmentService.removeById(body.get("id"));
        return Result.ok("删除成功");
    }
}
