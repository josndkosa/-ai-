package com.ecstudy.modules.work.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecstudy.modules.work.entity.UserInfo;
import com.ecstudy.modules.work.mapper.UserInfoMapper;
import com.ecstudy.modules.work.service.UserInfoService;
import org.springframework.stereotype.Service;

@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements UserInfoService {
} 