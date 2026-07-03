package com.stack.api.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.stack.api.entity.Department;
import com.stack.api.entity.User;
import com.stack.api.pojo.Result;
import com.stack.api.pojo.UserInfo;
import com.stack.api.service.IDepartmentService;
import com.stack.api.service.IUserService;
import com.stack.api.utils.CommonUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "认证相关")
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private IUserService userService;

    @Autowired
    private IDepartmentService departmentService;

    @ApiOperation("登录")
    @PostMapping("/login")
    public Result login(@RequestBody com.stack.api.pojo.LoginVo vo) {
        String md5 = CommonUtil.getMD5Hash(vo.getPassword());
        User user = userService.selectByUsername(vo.getUsername());
        if (user == null || !user.getPassword().equals(md5)) {
            return Result.error("用户名或密码错误");
        }
        StpUtil.login(user.getId());
        UserInfo info = buildUserInfo(user);
        info.setToken(StpUtil.getTokenValue());
        return Result.data(info);
    }

    @ApiOperation("获取当前用户信息")
    @GetMapping("/user/info")
    public Result getUserInfo() {
        int userId = StpUtil.getLoginIdAsInt();
        User user = userService.getById(userId);
        if (user == null) return Result.error("用户不存在");
        return Result.data(buildUserInfo(user));
    }

    @ApiOperation("退出登录")
    @PostMapping("/user/logout")
    public Result logout() {
        StpUtil.logout();
        return Result.ok("退出成功");
    }

    private UserInfo buildUserInfo(User user) {
        UserInfo info = new UserInfo();
        info.setId(user.getId());
        info.setUsername(user.getUsername());
        info.setNickname(user.getNickname());
        info.setEmail(user.getEmail());
        info.setPhone(user.getPhone());
        info.setAvatar(user.getAvatar());
        info.setDepartmentId(user.getDepartmentId());
        info.setPosition(user.getPosition());
        info.setRole(user.getRole());
        if (user.getDepartmentId() != null) {
            Department dept = departmentService.getById(user.getDepartmentId());
            if (dept != null) info.setDepartmentName(dept.getName());
        }
        return info;
    }
}
