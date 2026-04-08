package com.ecstudy.modules.sys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecstudy.modules.sys.entity.UserRole;
import com.ecstudy.modules.sys.mapper.UserRoleMapper;
import com.ecstudy.modules.sys.service.UserRoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户角色表Service
 */
@Service
@Transactional(readOnly = true)
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements UserRoleService {
	
}
