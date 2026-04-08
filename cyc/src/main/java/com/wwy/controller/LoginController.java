package com.wwy.controller;

import com.wwy.common.Result;
import com.wwy.pojo.UserInfo;
import com.wwy.pojo.Users;
import com.wwy.service.LoginService;
import com.wwy.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class LoginController {
    @Autowired
    private LoginService loginService;

    // 登录功能
    @PostMapping("/login")
    public Result login(@RequestBody Users user) {
        Users foundUser = loginService.login(user);
        if (foundUser != null) {
            // 检查用户状态
            if (foundUser.getStatus() != null && !"active".equals(foundUser.getStatus())) {
                String message = "banned".equals(foundUser.getStatus()) ? 
                    "账号已被封禁，请联系管理员" : "账号已停用，请联系管理员";
                return Result.error(message);
            }

            // 更新最后登录时间
            foundUser.setLastLogin(Timestamp.valueOf(LocalDateTime.now()));
            loginService.updateLastLogin(foundUser);

            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", foundUser.getUserId());
            claims.put("username", foundUser.getUsername());
            String jwt = JwtUtils.generateJwt(claims); // JWT 包含了登录的信息
            claims.put("token", jwt);
            
            return Result.success(claims);
        }
        return Result.error("用户名或密码错误");
    }

    @PostMapping("/register")
    public Result register(@RequestBody Map<String, Object> request) {
        try {
            // 创建Users对象
            Users user = new Users();
            user.setUsername((String) request.get("username"));
            user.setPassword((String) request.get("password")); // 应该在Service层对密码进行加密
            user.setRole((String) request.get("role"));
            user.setStatus("active"); // 设置默认状态为激活
            user.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
            
            // 创建UserInfo对象 - 只保存基本信息
            UserInfo userInfo = new UserInfo();
            userInfo.setName((String) request.getOrDefault("name", "未命名"));
            userInfo.setPhoneNumber((String) request.get("phoneNumber"));
            userInfo.setEmail((String) request.get("email"));
            
            // 注册用户
            boolean result = loginService.register(user, userInfo);
            
            if (result) {
                return Result.success("注册成功");
            } else {
                return Result.error("注册失败，用户名或手机号/邮箱已存在");
            }
        } catch (Exception e) {
            log.error("注册异常", e);
            return Result.error("注册失败：" + e.getMessage());
        }
    }
}
