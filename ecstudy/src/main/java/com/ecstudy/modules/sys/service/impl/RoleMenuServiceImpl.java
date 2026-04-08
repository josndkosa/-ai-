package com.ecstudy.modules.sys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecstudy.modules.sys.entity.RoleMenu;
import com.ecstudy.modules.sys.mapper.RoleMenuMapper;
import com.ecstudy.modules.sys.service.RoleMenuService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 角色菜单表Service
 */
@Service
@Transactional(readOnly = true)
public class RoleMenuServiceImpl extends ServiceImpl<RoleMenuMapper, RoleMenu> implements RoleMenuService {
	
}
