package com.stack.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.stack.api.entity.User;

import java.util.List;

public interface IUserService extends IService<User> {
    User selectByUsername(String username);
    List<User> findAllUsers();
}
