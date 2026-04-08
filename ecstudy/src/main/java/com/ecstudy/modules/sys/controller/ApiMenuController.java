package com.ecstudy.modules.sys.controller;

import com.ecstudy.common.result.Result;
import com.ecstudy.common.result.ResultCode;
import com.ecstudy.common.web.BaseController;
import com.ecstudy.modules.sys.service.ExternalUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 菜单权限API控制器
 * 为外部系统提供菜单权限接口
 */
@RestController
@RequestMapping("/api/menu")
@CrossOrigin(origins = {"http://localhost:8080", "http://127.0.0.1:8080"})
public class ApiMenuController extends BaseController {
    
    private static final Logger log = LoggerFactory.getLogger(ApiMenuController.class);
    
    private final ExternalUserService externalUserService;
    
    @Value("${external.api.secret:ecstudy_api_secret_2024}")
    private String apiSecret;
    
    @Autowired
    public ApiMenuController(ExternalUserService externalUserService) {
        this.externalUserService = externalUserService;
    }
    
    /**
     * 测试接口
     */
    @GetMapping("/test")
    public Map<String, Object> test() {
        log.info("测试接口被调用");
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("message", "API正常工作");
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
    
    /**
     * 获取外部用户的菜单权限
     * @param externalUserId 外部用户ID
     * @param systemCode 系统代码，默认为wwy
     * @return 菜单数据
     */
    @GetMapping("userMenus")
    public Map<String, Object> getUserMenus(@RequestParam(required = false) Integer externalUserId, 
                              @RequestParam(defaultValue = "wwy") String systemCode,
                              @RequestHeader(value = "X-Api-Secret", required = false) String apiSecretHeader) {
        log.info("收到菜单请求: externalUserId={}, systemCode={}, X-Api-Secret={}", externalUserId, systemCode, apiSecretHeader);
        
        Map<String, Object> response = new HashMap<>();
        
        // 参数验证
        if (externalUserId == null) {
            log.warn("缺少必要参数: externalUserId");
            response.put("code", -1);
            response.put("message", "缺少必要参数: externalUserId");
            return response;
        }
        
        // 暂时取消API密钥验证
        /*
        if (apiSecretHeader == null || !apiSecretHeader.equals(apiSecret)) {
            log.warn("API密钥验证失败: {}", apiSecretHeader);
            response.put("code", -1);
            response.put("message", "未授权访问");
            return response;
        }
        */
        
        try {
            log.info("开始获取菜单数据: externalUserId={}, systemCode={}", externalUserId, systemCode);
            List<Map<String, Object>> menuData = externalUserService.getExternalUserMenuData(externalUserId, systemCode);
            if (menuData == null) {
                menuData = Collections.emptyList();
            }
            log.info("返回菜单数据: {}", menuData.size());
            
            response.put("code", 0);
            response.put("message", "成功");
            response.put("data", menuData);
            return response;
        } catch (Exception e) {
            log.error("获取菜单失败", e);
            response.put("code", -1);
            response.put("message", "获取菜单失败: " + e.getMessage());
            return response;
        }
    }
} 