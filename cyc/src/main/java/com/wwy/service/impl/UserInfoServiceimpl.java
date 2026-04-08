package com.wwy.service.impl;

import com.wwy.mapper.UserInfoMapper;
import com.wwy.pojo.UserInfo;
import com.wwy.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class UserInfoServiceimpl implements UserInfoService {
    @Autowired
    private UserInfoMapper userInfoMapper;


    @Override
    public List<UserInfo> getUserInfo(String userId) {
        return userInfoMapper.getUserInfo(userId);
    }

    @Override
    public void updateUserInfo(UserInfo userInfo) {
        userInfoMapper.updateUserInfo(userInfo);
    }
    
    @Override
    public void updateUserAvatar(int userId, String avatarUrl) {
        userInfoMapper.updateUserAvatar(userId, avatarUrl);
    }
}
