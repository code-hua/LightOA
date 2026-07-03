package com.stack.api.controller;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.stack.api.constant.ResultCode;
import com.stack.api.entity.User;
import com.stack.api.pojo.Result;
import com.stack.api.pojo.UserInfo;
import com.stack.api.pojo.UserVo;
import com.stack.api.service.impl.UserServiceImpl;
import com.stack.api.utils.CommonUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@Slf4j
@Api(tags = "用户相关")
@RestController
@RequestMapping("/user")
public class UsersController {


    @Autowired
    private UserServiceImpl userService;


    @ApiOperation(value = "登录")
    @PostMapping("/login")
    public Result login(@Validated @RequestBody UserVo vo) {
        String username = vo.getUsername();
        String password = vo.getPassword();
        String md5Hash = CommonUtil.getMD5Hash(password);
        User user = userService.selectUserInfo(username, md5Hash);
        if (user != null) {
            UserInfo userInfo = new UserInfo();
            userInfo.setUid(user.getId());
            userInfo.setUsername(user.getUsername());
            userInfo.setNickname(user.getNickname());
            StpUtil.login(user.getId());
            StpUtil.getSession().set("user", userInfo);
            userInfo.setToken(StpUtil.getTokenValue());
            return Result.data(userInfo);
        }
        return Result.ok(ResultCode.SUCCESS_LOGIN);
    }


    @ApiOperation(value = "获取用户信息")
    @GetMapping("/info")
    public Result userInfo() {
        UserInfo user = (UserInfo) StpUtil.getSession().get("user");
        return Result.data(user);
    }

    @ApiOperation(value = "退出登录")
    @GetMapping("/logout")
    public Result logout() {
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        Object loginId = tokenInfo.loginId;
        StpUtil.logout(loginId);
        return Result.ok("logout");
    }
}