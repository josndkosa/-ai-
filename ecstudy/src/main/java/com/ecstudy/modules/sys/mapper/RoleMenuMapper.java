package com.ecstudy.modules.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecstudy.modules.sys.entity.RoleMenu;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色菜单表DAO接口
 */
@Mapper
public interface RoleMenuMapper extends BaseMapper<RoleMenu> {
	
}
