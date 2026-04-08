package com.ecstudy.modules.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecstudy.common.service.Page;
import com.ecstudy.modules.sys.entity.Dict;
import com.ecstudy.modules.sys.entity.Role;

/**
 * 角色表Service
 */
public interface RoleService extends IService<Role> {

    void saveRoleAuth(Role role);

    /**
     * 根据entity查询数据列表
     * @param page 分页信息
     * @param entity 查询条件
     * @return
     */
    Page<Role> findPage(Page<Role> page, Role entity);
}
