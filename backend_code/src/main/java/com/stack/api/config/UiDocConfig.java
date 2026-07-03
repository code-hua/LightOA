package com.stack.api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class UiDocConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/dist/**")
                .addResourceLocations("classpath:/dist/")
                .setCachePeriod(3600); // 设置缓存时间
        registry.addResourceHandler("/")
                .addResourceLocations("classpath:/dist/index.html"); // 处理根路径请求
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/dist/"); // 处理其他静态资源
        registry.addResourceHandler("doc.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
    }
}