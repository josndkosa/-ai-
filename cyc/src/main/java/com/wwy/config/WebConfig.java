package com.wwy.config;

import com.wwy.interceptor.LoginCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
// 配置类
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginCheck loginCheck;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginCheck)
                .addPathPatterns("/**")
                .excludePathPatterns(
                    "/api/login", 
                    "/api/register", 
                    "/api/menu/**",  // 排除所有管理端菜单API，允许系统间调用
                    "/api/admin/menus"  // 排除管理菜单API，允许无需登录访问
                );
    }
}
