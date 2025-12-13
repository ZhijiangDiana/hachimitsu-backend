package com.zhijiangdiana.hachimitsu.configuration;

import com.zhijiangdiana.hachimitsu.interceptor.CloseConnectionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {

    @Autowired
    private CloseConnectionInterceptor closeConnectionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(closeConnectionInterceptor)
                .addPathPatterns("/meow/**"); // 需要关闭连接的 API 路径
    }
}
