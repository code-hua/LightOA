package com.stack.api.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.nio.file.Path;
import java.nio.file.Paths;


@Slf4j
public class RequestUtils {


    public static String index(String domain) {
        HttpResponse response = HttpRequest.get(domain + "/")
                .header("Content-Type", "application/json")
                .timeout(500000)
                .execute();
        String responseBody = response.body();
        log.info("calculation 原始响应: {}", responseBody);
        return responseBody;
    }



    public static String extractDocDirectory(String domain, String token, String inputPath, String uploadPath) {
        Path path = Paths.get(inputPath);
        String fileName = path.getFileName().toString();
        JSONObject requestBody = new JSONObject();
        requestBody.put("inputPath", uploadPath+fileName);
        HttpResponse response = HttpRequest.post(domain + "/directory")
                .header("Content-Type", "application/json")
                .header("token", token)
                .body(JSONUtil.toJsonStr(requestBody))
                .timeout(500000)
                .execute();
        String responseBody = response.body();
        log.info("calculation 原始响应: {}", responseBody);
        return responseBody;
    }





}
