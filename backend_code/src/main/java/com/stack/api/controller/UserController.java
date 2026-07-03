package com.stack.api.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.stack.api.entity.Department;
import com.stack.api.entity.User;
import com.stack.api.pojo.Result;
import com.stack.api.pojo.UserVo;
import com.stack.api.service.IDepartmentService;
import com.stack.api.service.IUserService;
import com.stack.api.utils.CommonUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private IUserService userService;

    @Autowired
    private IDepartmentService departmentService;

    @ApiOperation("用户列表")
    @GetMapping("/list")
    public Result list() {
        List<User> users = userService.list();
        List<Map<String, Object>> result = new ArrayList<>();
        for (User u : users) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", u.getId());
            map.put("username", u.getUsername());
            map.put("name", u.getNickname());
            map.put("email", u.getEmail());
            map.put("phone", u.getPhone());
            map.put("avatar", u.getAvatar());
            map.put("departmentId", u.getDepartmentId());
            map.put("position", u.getPosition());
            map.put("role", u.getRole());
            if (u.getDepartmentId() != null) {
                Department dept = departmentService.getById(u.getDepartmentId());
                map.put("departmentName", dept != null ? dept.getName() : "");
            } else {
                map.put("departmentName", "");
            }
            result.add(map);
        }
        return Result.data(result);
    }

    @ApiOperation("新增用户")
    @PostMapping("/add")
    public Result add(@RequestBody UserVo vo) {
        User user = new User();
        user.setUsername(vo.getUsername());
        user.setPassword(CommonUtil.getMD5Hash("123456"));
        user.setNickname(vo.getName());
        user.setEmail(vo.getEmail());
        user.setPhone(vo.getPhone());
        user.setAvatar(vo.getAvatar());
        user.setDepartmentId(vo.getDepartmentId());
        user.setPosition(vo.getPosition());
        user.setRole(vo.getRole());
        user.setStatus(1);
        user.setCreateTime(System.currentTimeMillis() / 1000);
        user.setUpdateTime(System.currentTimeMillis() / 1000);
        userService.save(user);
        return Result.ok("添加成功");
    }

    @ApiOperation("编辑用户")
    @PostMapping("/update")
    public Result update(@RequestBody UserVo vo) {
        User user = userService.getById(vo.getId());
        if (user == null) return Result.error("用户不存在");
        user.setNickname(vo.getName());
        user.setEmail(vo.getEmail());
        user.setPhone(vo.getPhone());
        user.setAvatar(vo.getAvatar());
        user.setDepartmentId(vo.getDepartmentId());
        user.setPosition(vo.getPosition());
        user.setRole(vo.getRole());
        user.setUpdateTime(System.currentTimeMillis() / 1000);
        userService.updateById(user);
        return Result.ok("更新成功");
    }

    @ApiOperation("删除用户")
    @PostMapping("/delete")
    public Result delete(@RequestBody Map<String, Integer> body) {
        userService.removeById(body.get("id"));
        return Result.ok("删除成功");
    }

    @ApiOperation("修改密码")
    @PostMapping("/password")
    public Result changePassword(@RequestBody com.stack.api.pojo.PasswordVo vo) {
        int userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsInt();
        User user = userService.getById(userId);
        if (user == null) return Result.error("用户不存在");
        String oldMd5 = CommonUtil.getMD5Hash(vo.getOldPassword());
        if (!user.getPassword().equals(oldMd5)) return Result.error("当前密码错误");
        user.setPassword(CommonUtil.getMD5Hash(vo.getNewPassword()));
        user.setUpdateTime(System.currentTimeMillis() / 1000);
        userService.updateById(user);
        return Result.ok("密码修改成功");
    }
}
