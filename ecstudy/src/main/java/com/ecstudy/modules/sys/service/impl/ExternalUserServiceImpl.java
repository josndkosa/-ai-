package com.ecstudy.modules.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecstudy.common.constants.DelFlag;
import com.ecstudy.common.constants.DisabledStatus;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.result.ResultCode;
import com.ecstudy.common.util.IdWorker;
import com.ecstudy.common.util.StringUtils;
import com.ecstudy.modules.sys.entity.ExternalUser;
import com.ecstudy.modules.sys.entity.Menu;
import com.ecstudy.modules.sys.entity.User;
import com.ecstudy.modules.sys.mapper.ExternalUserMapper;
import com.ecstudy.modules.sys.service.ExternalUserService;
import com.ecstudy.modules.sys.service.MenuService;
import com.ecstudy.modules.sys.service.UserService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Objects;

/**
 * 外部用户映射Service实现
 */
@Service
@Transactional(readOnly = true)
public class ExternalUserServiceImpl extends ServiceImpl<ExternalUserMapper, ExternalUser> implements ExternalUserService {

    private static final Logger log = LoggerFactory.getLogger(ExternalUserServiceImpl.class);

    private final UserService userService;
    private final MenuService menuService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public ExternalUserServiceImpl(UserService userService, MenuService menuService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.menuService = menuService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public ExternalUser getByExternalUserIdAndSystemCode(Integer externalUserId, String systemCode) {
        log.info("查询外部用户映射: externalUserId={}, systemCode={}", externalUserId, systemCode);
        ExternalUser user = baseMapper.findByExternalUserIdAndSystemCode(externalUserId, systemCode);
        log.info("查询结果: {}", user != null ? user.toString() : "null");
        return user;
    }

    @Override
    @Transactional(readOnly = false)
    public Result createOrUpdateMapping(Integer externalUserId, String externalUsername, String systemCode, Long[] roleIds) {
        try {
            // 检查映射是否已存在
            ExternalUser externalUser = getByExternalUserIdAndSystemCode(externalUserId, systemCode);
            
            if (externalUser == null) {
                // 创建内部用户
                User user = new User();
                user.setId(IdWorker.getId());
                user.setLoginName(systemCode + "_" + externalUserId);
                // 生成随机密码，因为不会直接登录这个账号
                String randomPassword = UUID.randomUUID().toString().substring(0, 12);
                user.setPassword(passwordEncoder.encode(randomPassword));
                user.setName(externalUsername);
                user.setDisabled(DisabledStatus.ENABLED);
                user.setCreateDate(new Date());
                user.setUpdateDate(new Date());
                user.setDelFlag(DelFlag.NORMAL);
                
                // 保存用户并分配角色
                Result result = userService.saveUser(user, roleIds);
                if (!Objects.equals(result.getCode(), ResultCode.SUCCESS.getCode())) {
                    return result;
                }
                
                // 创建映射
                externalUser = new ExternalUser();
                externalUser.setExternalUserId(externalUserId);
                externalUser.setExternalUsername(externalUsername);
                externalUser.setSystemCode(systemCode);
                externalUser.setUserId(user.getId());
                externalUser.setEnabled(1);
                externalUser.setCreateTime(new Date());
                externalUser.setUpdateTime(new Date());
                externalUser.setCreateBy("system");
                externalUser.setUpdateBy("system");
                
                baseMapper.insert(externalUser);
                return new Result().setMsg(ResultCode.SUCCESS.getCode(), "创建映射成功", externalUser);
            } else {
                // 更新映射的用户名
                externalUser.setExternalUsername(externalUsername);
                externalUser.setUpdateTime(new Date());
                externalUser.setUpdateBy("system");
                baseMapper.updateById(externalUser);
                
                // 更新现有映射的角色
                User user = userService.getById(externalUser.getUserId());
                if (user != null) {
                    Result result = userService.saveUser(user, roleIds);
                    if (!Objects.equals(result.getCode(), ResultCode.SUCCESS.getCode())) {
                        return result;
                    }
                    return new Result().setMsg(ResultCode.SUCCESS.getCode(), "更新映射成功", externalUser);
                } else {
                    return new Result().setMsg(ResultCode.FAIL.getCode(), "未找到对应的内部用户", null);
                }
            }
        } catch (Exception e) {
            log.error("创建或更新映射失败", e);
            return new Result().setMsg(ResultCode.FAIL.getCode(), "操作失败: " + e.getMessage(), null);
        }
    }

    @Override
    public List<Menu> getExternalUserMenus(Integer externalUserId, String systemCode) {
        log.info("获取外部用户菜单: externalUserId={}, systemCode={}", externalUserId, systemCode);
        ExternalUser externalUser = getByExternalUserIdAndSystemCode(externalUserId, systemCode);
        if (externalUser != null) {
            log.info("找到外部用户映射: userId={}", externalUser.getUserId());
            List<Menu> menus = menuService.findMenuByUserId(externalUser.getUserId());
            log.info("获取到菜单数量: {}", menus.size());
            return menus;
        }
        log.warn("未找到外部用户映射");
        return Collections.emptyList();
    }
    
    @Override
    public List<Map<String, Object>> getExternalUserMenuData(Integer externalUserId, String systemCode) {
        log.info("获取外部用户菜单数据: externalUserId={}, systemCode={}", externalUserId, systemCode);
        List<Menu> menus = getExternalUserMenus(externalUserId, systemCode);
        List<Map<String, Object>> menuData = convertMenusToData(menus);
        log.info("转换后的菜单数据数量: {}", menuData.size());
        return menuData;
    }
    
    /**
     * 将菜单转换为前端需要的格式
     */
    private List<Map<String, Object>> convertMenusToData(List<Menu> menuList) {
        List<Map<String, Object>> result = Lists.newArrayList();
        
        // 获取一级菜单
        List<Menu> rootMenus = Lists.newArrayList();
        for (Menu menu : menuList) {
            if (menu.getParentId() != null && menu.getParentId() == 1L) {
                rootMenus.add(menu);
            }
        }
        
        log.info("一级菜单数量: {}", rootMenus.size());
        
        // 递归构建菜单树
        for (Menu rootMenu : rootMenus) {
            Map<String, Object> menuMap = Maps.newHashMap();
            menuMap.put("id", rootMenu.getId());
            menuMap.put("name", rootMenu.getName());
            menuMap.put("icon", rootMenu.getIcon());
            menuMap.put("path", rootMenu.getHref());
            menuMap.put("permission", rootMenu.getPermission());
            
            // 处理子菜单
            List<Map<String, Object>> children = getChildMenus(menuList, rootMenu.getId());
            if (!children.isEmpty()) {
                menuMap.put("children", children);
            }
            
            result.add(menuMap);
        }
        
        return result;
    }
    
    /**
     * 递归获取子菜单
     */
    private List<Map<String, Object>> getChildMenus(List<Menu> menuList, Long parentId) {
        List<Map<String, Object>> childMenus = Lists.newArrayList();
        
        for (Menu menu : menuList) {
            if (menu.getParentId() != null && menu.getParentId().equals(parentId)) {
                Map<String, Object> menuMap = Maps.newHashMap();
                menuMap.put("id", menu.getId());
                menuMap.put("name", menu.getName());
                menuMap.put("icon", menu.getIcon());
                menuMap.put("path", menu.getHref());
                menuMap.put("permission", menu.getPermission());
                
                // 递归处理子菜单
                List<Map<String, Object>> children = getChildMenus(menuList, menu.getId());
                if (!children.isEmpty()) {
                    menuMap.put("children", children);
                }
                
                childMenus.add(menuMap);
            }
        }
        
        return childMenus;
    }
} 