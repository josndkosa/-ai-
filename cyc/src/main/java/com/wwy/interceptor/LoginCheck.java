package com.wwy.interceptor;

import com.alibaba.fastjson.JSONObject;
import com.wwy.common.Result;
import com.wwy.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Slf4j
@Component
public class LoginCheck implements HandlerInterceptor {
    
    @Value("${external.api.secret:ecstudy_api_secret_2024}")
    private String apiSecret;
    
    @Override       //目标资源方法运行前，返回true：放行 返回false：拦截
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
        // 将ServletRequest和ServletResponse转换为HttpServletRequest和HttpServletResponse

        // 获取请求的URL并打印日志
        String url = req.getRequestURI().toString();
        log.info("拦截的请求路径：{}", url);

        // 检查是否为登录请求，是则直接放行
        if (url.contains("login")) {
            log.info("登录操作，放行");
            return true;
        }
        
        // 检查是否包含API密钥头，如果有且匹配，则放行
        String apiSecretHeader = req.getHeader("X-Api-Secret");
        if (StringUtils.hasLength(apiSecretHeader) && apiSecretHeader.equals(apiSecret)) {
            log.info("API密钥验证通过，放行");
            return true;
        }

        // 从请求头中获取token并检查是否为空
        String jwt = req.getHeader("token");
        if (!StringUtils.hasLength(jwt)) {
            // 如果token为空，返回未登录的信息
            log.info("请求头token为空，返回未登录的信息");
            Result error = Result.error("未登录或身份过期，请重新登录");
            String notLogin = JSONObject.toJSONString(error);
            resp.getWriter().write(notLogin);
            return false;
        }

        // 尝试解析token，判断用户是否登录
        try {
            JwtUtils.parseJwt(jwt);
        } catch (Exception e) {
            // 解析失败，返回未登录信息
            e.printStackTrace();
            log.info("解析令牌失败，返回未登录信息");
            Result error = Result.error("NOT_LOGIN");
            String notLogin = JSONObject.toJSONString(error);
            resp.getWriter().write(notLogin);
            return false;
        }

        // 用户已登录，放行请求
        log.info("登录成功，放行");
        return true;
    }

    @Override       //目标资源方法运行后运行
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        System.out.println("postHandle ...");
    }

    @Override       //视图渲染完毕运行，最后运行
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        System.out.println("afterCompletion...");
    }
}
