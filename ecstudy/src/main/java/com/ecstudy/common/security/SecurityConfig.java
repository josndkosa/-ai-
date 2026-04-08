package com.ecstudy.common.security;

import com.ecstudy.common.handle.CustomAccessDeniedHandler;
import com.ecstudy.common.handle.MyAuthenticationSuccessHandler;
import com.ecstudy.modules.admin.service.UserDetailImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailImpl userDetailImpl;


    private final CustomAccessDeniedHandler accessDeniedHandler;

    @Autowired
    public SecurityConfig(UserDetailImpl userDetailImpl, CustomAccessDeniedHandler accessDeniedHandler){
        this.userDetailImpl = userDetailImpl;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/static/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/login").permitAll() // 允许GET请求访问登录页面
                        .requestMatchers(HttpMethod.POST, "/login").permitAll() // 允许POST请求访问登录处理路径
                        .requestMatchers("/api/test/**").permitAll() // 允许访问测试API
                        .requestMatchers("/api/menu/**").permitAll() // 允许访问菜单API
                        .requestMatchers("/sso/**").permitAll() // 允许SSO相关的请求
                        .anyRequest().permitAll()
                )
                .formLogin(form -> form
                        .loginPage("/login") // 到登录页面的地址
                        .loginProcessingUrl("/login") // 登录提交的地址
                        .successHandler(new MyAuthenticationSuccessHandler("/"))
                        .failureUrl("/login?error")
                        .permitAll()
                )
                // 配置会话失效后进入登录页面
                .sessionManagement(session -> session
                        .maximumSessions(1) // 限制同一用户只能有一个会话
                        .expiredUrl("/login?expired") // 会话过期后的跳转URL
                        .and()
                        .invalidSessionUrl("/login") // 无效会话的跳转URL
                        .sessionFixation().migrateSession() // 防止会话固定攻击
                )
                .csrf(csrf -> csrf.disable() // 禁用CSRF保护，开发时可以关闭，生产一定要开启
                )
                .headers(headers -> headers
                        .frameOptions(frameOptions -> frameOptions.sameOrigin()) // 允许同源iframe
                )
                .exceptionHandling(handling ->
                        handling.accessDeniedHandler(accessDeniedHandler))
                .userDetailsService(userDetailImpl); // 显式注册
        return http.build();
    }

    // 如果用户已经登录响应到首页
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {
            response.sendRedirect("/");
        };
    }

    @Bean
    public LogoutSuccessHandler logoutSuccessHandler() {
        return (request, response, authentication) -> {
            response.sendRedirect("/login?logout");
        };
    }

    @Bean
    public PasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
    