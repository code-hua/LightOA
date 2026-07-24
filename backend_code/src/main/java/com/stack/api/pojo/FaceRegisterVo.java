package com.stack.api.pojo;

import lombok.Data;

import java.util.List;

@Data
public class FaceRegisterVo {
    private String username;
    private List<Float> embedding;
}
