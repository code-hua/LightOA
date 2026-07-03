package com.stack.api.pojo;

import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;
import org.hibernate.validator.constraints.URL;

import javax.validation.Valid;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@Data
public class DemoVo {

    @NotNull(message = "参数不能为空")
    private String name;

    @Range(min = 1, max = 200, message = "age 范围 1-200")
    private Integer age;

    @NotBlank(message = "logoName 不能是空字符串")
    @Length(min=1,max=10, message = "1-10")
    private String logoName;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式错误")
    private String phone;

    @Email(message = "邮箱格式错误")
    private String email;

    @NotNull(message = "logo 参数不能为空")
    @URL(message = "logo必须是一个url地址")
    private String logo;


    @Valid  // 校验嵌套对象
    private DemoVo vo;


}
