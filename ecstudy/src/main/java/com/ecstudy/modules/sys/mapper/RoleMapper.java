package com.ecstudy.modules.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecstudy.modules.sys.entity.Dict;
import com.ecstudy.modules.sys.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色表DAO接口
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {


    /**
     * 维护角色与菜单权限关系
     * @param role
     * @return
     */
    int deleteRoleMenu(Role role);

    /**
     * 角色列表
     * @param role
     * @return
     */
    List<Role> findList(@Param("role") Role role);
}
