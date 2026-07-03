package com.stack.api.pojo;

import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotNull;

@Data
public class DeleteVo {

    @NotNull(message = "id 参数不能为空")
    @Range(min = 1, message = "输入id大于1")
    private Integer id;




}
