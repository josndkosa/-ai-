package com.wwy.controller;

import com.wwy.common.Result;
import com.wwy.service.AdminMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 管理菜单控制器
 * 为前端提供获取管理端菜单的接口
 */
@RestController
@RequestMapping("/api/admin")
public class AdminMenuController {
    
    @Autowired
    private AdminMenuService adminMenuService;
    
    /**
     * 获取用户的管理菜单
     * @param userId 用户ID，如果为空则默认使用1
     * @return 菜单数据
     */
    @GetMapping("/menus")
    public Result getAdminMenus(@RequestParam(required = false) Integer userId) {
        // 如果userId为空，使用默认值1
        if (userId == null) {
            userId = 1;
        }
        
        List<Map<String, Object>> menus = adminMenuService.getAdminMenus(userId);
        // 使用统一的成功返回格式，code为0表示成功
        return Result.success(menus);
    }
} 