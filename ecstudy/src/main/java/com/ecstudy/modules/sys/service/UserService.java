package com.ecstudy.modules.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.service.Page;
import com.ecstudy.modules.sys.entity.User;

/**
 * 系统用户表Service
 */
public interface UserService extends IService<User> {

    /**
     * 根据登录名获取用户信息
     *
     * @param loginName
     * @return
     */
    User getUserByLoginName(String loginName);

    /**
     * 根据entity查询数据列表
     * @param page 分页信息
     * @param entity 查询条件
     * @return
     */
    Page<User> findPage(Page<User> page, User entity);

    /**
     * 保存用户角色信息
     * @param user
     * @param roleIds
     * @return
     */
    Result saveUser(User user, Long[] roleIds);

    /**
     * 删除用户
     * @param ids
     */
    void deleteUser(String ids);
}
