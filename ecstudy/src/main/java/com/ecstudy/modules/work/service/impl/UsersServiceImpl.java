package com.ecstudy.modules.work.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecstudy.modules.work.entity.Users;
import com.ecstudy.modules.work.mapper.UsersMapper;
import com.ecstudy.modules.work.service.UsersService;
import org.springframework.stereotype.Service;

@Service
public class UsersServiceImpl extends ServiceImpl<UsersMapper, Users> implements UsersService {
} 