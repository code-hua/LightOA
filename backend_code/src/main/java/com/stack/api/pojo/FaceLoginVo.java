package com.stack.api.pojo;

import lombok.Data;

import java.util.List;

@Data
public class FaceLoginVo {
    private List<Float> embedding;
}
