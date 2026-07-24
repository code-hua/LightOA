package com.stack.api.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.stack.api.entity.Department;
import com.stack.api.entity.User;
import com.stack.api.pojo.FaceLoginVo;
import com.stack.api.pojo.FaceRegisterVo;
import com.stack.api.pojo.Result;
import com.stack.api.pojo.UserInfo;
import com.stack.api.service.IDepartmentService;
import com.stack.api.service.IUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "人脸识别相关")
@RestController
public class FaceController {

    @Autowired
    private IUserService userService;

    @Autowired
    private IDepartmentService departmentService;

    @ApiOperation("人脸注册")
    @PostMapping("/api/face/register")
    public Result registerFace(@RequestBody FaceRegisterVo vo) {
        if (vo.getUsername() == null || vo.getUsername().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (vo.getEmbedding() == null || vo.getEmbedding().isEmpty()) {
            return Result.error("人脸特征不能为空");
        }

        User user = userService.selectByUsername(vo.getUsername());
        if (user == null) {
            return Result.error("用户不存在");
        }

        List<User> allUsers = userService.findAllUsers();
        for (User u : allUsers) {
            if (u.getId().equals(user.getId())) continue;
            if (u.getHasFace() == null || u.getHasFace() != 1) continue;
            if (u.getFaceEmbedding() == null || u.getFaceEmbedding().isEmpty()) continue;

            List<Float> storedEmbedding = stringToFloatList(u.getFaceEmbedding());
            float score = cosineSimilarity(vo.getEmbedding(), storedEmbedding);
            if (score > 0.6f) {
                return Result.error("该人脸已被其他用户注册");
            }
        }

        String embeddingJson = floatListToString(vo.getEmbedding());
        user.setFaceEmbedding(embeddingJson);
        user.setHasFace(1);
        user.setUpdateTime(System.currentTimeMillis());
        userService.updateById(user);

        return Result.ok("人脸注册成功");
    }

    @ApiOperation("人脸登录")
    @PostMapping("/auth/login/face")
    public Result loginFace(@RequestBody FaceLoginVo vo) {
        if (vo.getEmbedding() == null || vo.getEmbedding().isEmpty()) {
            return Result.error("人脸特征不能为空");
        }

        List<User> users = userService.findAllUsers();
        User bestMatch = null;
        float bestScore = 0;

        for (User user : users) {
            if (user.getHasFace() == null || user.getHasFace() != 1 
                    || user.getFaceEmbedding() == null || user.getFaceEmbedding().isEmpty()) {
                continue;
            }

            List<Float> storedEmbedding = stringToFloatList(user.getFaceEmbedding());
            float score = cosineSimilarity(vo.getEmbedding(), storedEmbedding);

            if (score > 0.6f && score > bestScore) {
                bestScore = score;
                bestMatch = user;
            }
        }

        if (bestMatch == null) {
            return Result.error(40002, "未识别到已注册的人脸");
        }

        StpUtil.login(bestMatch.getId());

        Map<String, Object> result = new HashMap<>();
        UserInfo userInfo = buildUserInfo(bestMatch);
        userInfo.setToken(StpUtil.getTokenValue());
        result.put("user", userInfo);
        result.put("score", bestScore);

        return Result.data(result);
    }

    @ApiOperation("获取人脸状态")
    @GetMapping("/api/face/status")
    public Result getFaceStatus(@RequestParam String username) {
        if (username == null || username.isEmpty()) {
            return Result.error("用户名不能为空");
        }

        User user = userService.selectByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("hasFace", user.getHasFace() != null && user.getHasFace() == 1);

        return Result.data(result);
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

    private String floatListToString(List<Float> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(list.get(i));
        }
        sb.append("]");
        return sb.toString();
    }

    private List<Float> stringToFloatList(String s) {
        s = s.replaceAll("[\\[\\]\\s]", "");
        if (s.isEmpty()) return List.of();
        
        String[] parts = s.split(",");
        return java.util.Arrays.stream(parts)
                .map(String::trim)
                .map(Float::parseFloat)
                .toList();
    }

    private float cosineSimilarity(List<Float> a, List<Float> b) {
        if (a.size() != b.size() || a.isEmpty()) {
            return 0;
        }

        float dotProduct = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.size(); i++) {
            dotProduct += a.get(i) * b.get(i);
            normA += a.get(i) * a.get(i);
            normB += b.get(i) * b.get(i);
        }

        if (normA == 0 || normB == 0) {
            return 0;
        }

        return dotProduct / ((float) Math.sqrt(normA) * (float) Math.sqrt(normB));
    }
}
