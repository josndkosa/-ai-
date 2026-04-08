package com.ecstudy.modules.sys.controller;

import com.ecstudy.common.result.Result;
import com.ecstudy.common.result.ResultCode;
import com.ecstudy.modules.admin.entity.MyUserDetail;
import com.ecstudy.modules.sys.entity.ExternalUser;
import com.ecstudy.modules.sys.entity.User;
import com.ecstudy.modules.sys.mapper.UserRoleMapper;
import com.ecstudy.modules.sys.service.ExternalUserService;
import com.ecstudy.modules.sys.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 单点登录控制器
 */
@Controller
@RequestMapping("/sso")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080", "https://wangweiye.top:3000", "https://admin.wangweiye.top"}, allowCredentials = "true")
public class SsoController {

    private static final Logger log = LoggerFactory.getLogger(SsoController.class);
    
    // 存储临时token，生产环境建议使用Redis
    private static final ConcurrentHashMap<String, SsoToken> TOKEN_MAP = new ConcurrentHashMap<>();
    
    @Autowired
    private ExternalUserService externalUserService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private UserRoleMapper userRoleMapper;
    
    /**
     * 生成SSO Token接口（供Vue前端调用）
     */
    @GetMapping("/generateToken")
    @ResponseBody
    public Result generateToken(
            @RequestParam Integer externalUserId,
            @RequestParam String systemCode,
            @RequestParam(required = false) String targetUrl) {
        
        log.info("生成SSO Token: externalUserId={}, systemCode={}, targetUrl={}", externalUserId, systemCode, targetUrl);
        
        // 查询外部用户映射
        ExternalUser externalUser = externalUserService.getByExternalUserIdAndSystemCode(externalUserId, systemCode);
        if (externalUser == null) {
            log.warn("用户映射不存在: externalUserId={}, systemCode={}", externalUserId, systemCode);
            return new Result(ResultCode.FAIL.getCode(), "用户映射不存在");
        }
        
        // 生成临时token
        String token = UUID.randomUUID().toString();
        
        // 创建token信息对象
        SsoToken ssoToken = new SsoToken();
        ssoToken.setToken(token);
        ssoToken.setExternalUserId(externalUserId);
        ssoToken.setSystemCode(systemCode);
        ssoToken.setTargetUrl(targetUrl);
        ssoToken.setExpiryTime(System.currentTimeMillis() + 10 * 60 * 1000); // 10分钟有效期
        
        // 存储token
        TOKEN_MAP.put(token, ssoToken);
        
        log.info("SSO Token生成成功: {}", token);
        
        Result result = new Result(ResultCode.SUCCESS.getCode(), "Token生成成功");
        result.setMsg(ResultCode.SUCCESS.getCode(), "Token生成成功", token);
        return result;
    }
    
    /**
     * SSO登录处理
     */
    @GetMapping("/login")
    public void login(
            @RequestParam String token,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        
        log.info("SSO登录请求: token={}", token);
        
        // 获取并验证token
        SsoToken ssoToken = TOKEN_MAP.get(token);
        if (ssoToken == null || System.currentTimeMillis() > ssoToken.getExpiryTime()) {
            log.warn("无效的SSO Token: {}", token);
            response.sendRedirect("/login?error=invalid_token");
            return;
        }
        
        // 一次性token，使用后立即删除
        TOKEN_MAP.remove(token);
        
        // 查询外部用户映射
        ExternalUser externalUser = externalUserService.getByExternalUserIdAndSystemCode(
                ssoToken.getExternalUserId(), ssoToken.getSystemCode());
        
        if (externalUser == null) {
            log.warn("用户映射不存在: externalUserId={}, systemCode={}", 
                    ssoToken.getExternalUserId(), ssoToken.getSystemCode());
            response.sendRedirect("/login?error=user_not_found");
            return;
        }
        
        // 根据映射查找内部用户
        User user = userService.getById(externalUser.getUserId());
        if (user == null) {
            log.warn("内部用户不存在: userId={}", externalUser.getUserId());
            response.sendRedirect("/login?error=internal_user_not_found");
            return;
        }
        
        try {
            // 获取用户角色
            String roles = userRoleMapper.getUserRole(user.getId());
            
            // 创建用户详情
            MyUserDetail userDetail = new MyUserDetail(
                    user.getLoginName(), 
                    user.getPassword(),
                    user.getId(),
                    user.getName(),
                    AuthorityUtils.commaSeparatedStringToAuthorityList(roles)
            );
            
            // 创建认证对象
            Authentication auth = new UsernamePasswordAuthenticationToken(
                    userDetail, null, userDetail.getAuthorities());
            
            // 创建安全上下文
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            
            // 设置安全上下文
            SecurityContextHolder.setContext(context);
            
            // 保存安全上下文到会话
            HttpSession session = request.getSession(true);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
            
            // 添加其他会话属性
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            
            log.info("SSO登录成功: userId={}, username={}, sessionId={}", 
                    user.getId(), user.getLoginName(), session.getId());
            
            // 重定向到目标URL或默认首页
            String targetUrl = ssoToken.getTargetUrl();
            if (targetUrl == null || targetUrl.isEmpty()) {
                targetUrl = "/";
            }
            
            log.info("重定向到: {}", targetUrl);
            response.sendRedirect(targetUrl);
        } catch (Exception e) {
            log.error("SSO登录处理异常", e);
            response.sendRedirect("/login?error=internal_error");
        }
    }
    
    /**
     * SSO Token信息类
     */
    static class SsoToken {
        private String token;
        private Integer externalUserId;
        private String systemCode;
        private String targetUrl;
        private long expiryTime;
        
        // getter和setter方法
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        
        public Integer getExternalUserId() { return externalUserId; }
        public void setExternalUserId(Integer externalUserId) { this.externalUserId = externalUserId; }
        
        public String getSystemCode() { return systemCode; }
        public void setSystemCode(String systemCode) { this.systemCode = systemCode; }
        
        public String getTargetUrl() { return targetUrl; }
        public void setTargetUrl(String targetUrl) { this.targetUrl = targetUrl; }
        
        public long getExpiryTime() { return expiryTime; }
        public void setExpiryTime(long expiryTime) { this.expiryTime = expiryTime; }
    }
} 