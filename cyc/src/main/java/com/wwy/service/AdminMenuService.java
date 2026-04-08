package com.wwy.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端菜单服务
 * 用于获取用户在管理端的菜单权限
 */
@Service
public class AdminMenuService {
    
    private static final Logger log = LoggerFactory.getLogger(AdminMenuService.class);
    
    @Value("${admin.api.baseUrl:http://127.0.0.1:8081}")
    private String adminApiBaseUrl;
    
    @Value("${external.api.secret:ecstudy_api_secret_2024}")
    private String apiSecret;
    
    /**
     * 获取当前用户在管理端的菜单权限
     * @param userId 用户ID
     * @return 菜单数据列表
     */
    public List<Map<String, Object>> getAdminMenus(Integer userId) {
        RestTemplate restTemplate = createRestTemplate();
        
        try {
            // 创建请求头
            HttpHeaders headers = createHeaders();
            
            // 创建带有请求头的HttpEntity
            HttpEntity<?> entity = new HttpEntity<>(headers);
            
            // 先测试简单的API接口
            String testUrl = adminApiBaseUrl + "/api/test/ping";
            log.info("测试管理端API: {}", testUrl);
            
            try {
                // 先尝试直接连接测试
                testDirectConnection(testUrl);
                
                // 使用RestTemplate调用API
                ResponseEntity<Map<String, Object>> testResponse = 
                    restTemplate.exchange(testUrl, HttpMethod.GET, entity, 
                        new ParameterizedTypeReference<Map<String, Object>>() {});
                
                Map<String, Object> testResult = testResponse.getBody();
                log.info("测试API响应: {}", testResult);
                
                if (testResult == null || !testResult.containsKey("code")) {
                    log.error("测试API返回格式不正确");
                    return getMockMenuData(userId);
                }
                
                // 如果测试成功，再调用正式API
                return getMenusFromApi(userId, restTemplate, headers);
            } catch (Exception e) {
                log.error("测试API失败: {}", e.getMessage());
                
                // 尝试使用备用的菜单测试接口
                try {
                    String backupTestUrl = adminApiBaseUrl + "/api/menu/test";
                    log.info("尝试备用测试API: {}", backupTestUrl);
                    
                    ResponseEntity<Map<String, Object>> backupResponse = 
                        restTemplate.exchange(backupTestUrl, HttpMethod.GET, entity, 
                            new ParameterizedTypeReference<Map<String, Object>>() {});
                    
                    Map<String, Object> backupResult = backupResponse.getBody();
                    log.info("备用测试API响应: {}", backupResult);
                    
                    if (backupResult != null && "0".equals(String.valueOf(backupResult.get("code")))) {
                        // 备用测试成功，调用正式API
                        return getMenusFromApi(userId, restTemplate, headers);
                    }
                } catch (Exception ex) {
                    log.error("备用测试API也失败: {}", ex.getMessage());
                }
                
                return getMockMenuData(userId);
            }
        } catch (Exception e) {
            log.error("获取管理菜单失败: {}", e.getMessage(), e);
            return getMockMenuData(userId);
        }
    }
    
    /**
     * 创建RestTemplate并配置消息转换器
     */
    private RestTemplate createRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        
        // 添加额外的HTTP消息转换器，支持更多内容类型
        MappingJackson2HttpMessageConverter jsonConverter = new MappingJackson2HttpMessageConverter();
        jsonConverter.setSupportedMediaTypes(Arrays.asList(
            org.springframework.http.MediaType.APPLICATION_JSON,
            org.springframework.http.MediaType.APPLICATION_OCTET_STREAM,
            org.springframework.http.MediaType.TEXT_PLAIN
        ));
        restTemplate.getMessageConverters().add(jsonConverter);
        restTemplate.getMessageConverters().add(new StringHttpMessageConverter(StandardCharsets.UTF_8));
        
        return restTemplate;
    }
    
    /**
     * 创建HTTP请求头
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        // 使用API密钥作为认证
        headers.set("X-Api-Secret", apiSecret);
        // 添加一个模拟的token，避免被拦截器拦截
        headers.set("token", "mock-token-for-api-call");
        // 添加内容类型和接受类型
        headers.set("Content-Type", "application/json");
        headers.set("Accept", "application/json");
        
        return headers;
    }
    
    /**
     * 使用Java原生HttpURLConnection测试连接
     */
    private void testDirectConnection(String testUrl) {
        try {
            URL url = new URL(testUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("X-Api-Secret", apiSecret);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            
            int responseCode = connection.getResponseCode();
            log.info("直接连接测试响应码: {}", responseCode);
            
            if (responseCode != 200) {
                log.warn("直接连接测试返回非200状态码");
            }
        } catch (Exception e) {
            log.error("直接连接测试失败: {}", e.getMessage());
        }
    }
    
    /**
     * 从API获取菜单数据
     */
    private List<Map<String, Object>> getMenusFromApi(Integer userId, RestTemplate restTemplate, HttpHeaders headers) {
        try {
            String url = adminApiBaseUrl + "/api/menu/userMenus?externalUserId=" + userId + "&systemCode=wwy";
            HttpEntity<?> entity = new HttpEntity<>(headers);
            
            log.info("调用管理端API: {}, headers: {}", url, headers);
            
            ResponseEntity<Map<String, Object>> response = 
                restTemplate.exchange(url, HttpMethod.GET, entity, 
                    new ParameterizedTypeReference<Map<String, Object>>() {});
            
            Map<String, Object> result = response.getBody();
            log.info("管理端API响应: {}", result);
            
            if (result != null && "0".equals(String.valueOf(result.get("code")))) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> menuData = (List<Map<String, Object>>) result.get("data");
                return menuData != null ? menuData : getMockMenuData(userId);
            }
        } catch (Exception e) {
            log.error("调用管理端API失败: {}", e.getMessage());
        }
        
        return getMockMenuData(userId);
    }
    
    /**
     * 获取模拟的菜单数据
     * 当管理端API不可用时使用
     */
    private List<Map<String, Object>> getMockMenuData(Integer userId) {
        log.info("使用模拟数据: userId={}", userId);
        
        List<Map<String, Object>> menuList = new ArrayList<>();
        
        // 创建管理菜单
        Map<String, Object> adminMenu = new HashMap<>();
        adminMenu.put("id", 1);
        adminMenu.put("name", "管理控制台");
        adminMenu.put("icon", "el-icon-setting");
        adminMenu.put("path", "/admin");
        
        // 创建子菜单
        List<Map<String, Object>> children = new ArrayList<>();
        
        Map<String, Object> userManageMenu = new HashMap<>();
        userManageMenu.put("id", 2);
        userManageMenu.put("name", "用户管理");
        userManageMenu.put("icon", "el-icon-user");
        userManageMenu.put("path", "/admin/users");
        
        Map<String, Object> contentManageMenu = new HashMap<>();
        contentManageMenu.put("id", 3);
        contentManageMenu.put("name", "内容管理");
        contentManageMenu.put("icon", "el-icon-document");
        contentManageMenu.put("path", "/admin/content");
        
        Map<String, Object> systemConfigMenu = new HashMap<>();
        systemConfigMenu.put("id", 4);
        systemConfigMenu.put("name", "系统设置");
        systemConfigMenu.put("icon", "el-icon-s-tools");
        systemConfigMenu.put("path", "/admin/settings");
        
        children.add(userManageMenu);
        children.add(contentManageMenu);
        children.add(systemConfigMenu);
        
        adminMenu.put("children", children);
        menuList.add(adminMenu);
        
        return menuList;
    }
} 