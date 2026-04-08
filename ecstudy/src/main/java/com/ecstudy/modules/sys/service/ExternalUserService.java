package com.ecstudy.modules.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecstudy.common.result.Result;
import com.ecstudy.modules.sys.entity.ExternalUser;
import com.ecstudy.modules.sys.entity.Menu;

import java.util.List;
import java.util.Map;

/**
 * 外部用户映射Service
 */
public interface ExternalUserService extends IService<ExternalUser> {

    /**
     * 根据外部用户ID和系统代码查询映射关系
     * @param externalUserId 外部用户ID
     * @param systemCode 系统代码
     * @return 映射关系
     */
    ExternalUser getByExternalUserIdAndSystemCode(Integer externalUserId, String systemCode);

    /**
     * 为外部用户创建或更新映射关系
     * @param externalUserId 外部用户ID
     * @param externalUsername 外部用户名
     * @param systemCode 系统代码
     * @param roleIds 角色ID数组
     * @return 操作结果
     */
    Result createOrUpdateMapping(Integer externalUserId, String externalUsername, String systemCode, Long[] roleIds);

    /**
     * 获取外部用户的菜单权限
     * @param externalUserId 外部用户ID
     * @param systemCode 系统代码
     * @return 菜单列表
     */
    List<Menu> getExternalUserMenus(Integer externalUserId, String systemCode);
    
    /**
     * 获取外部用户的菜单权限(前端格式)
     * @param externalUserId 外部用户ID
     * @param systemCode 系统代码
     * @return 菜单数据
     */
    List<Map<String, Object>> getExternalUserMenuData(Integer externalUserId, String systemCode);
} 