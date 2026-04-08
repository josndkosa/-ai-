package com.wwy.service;

import com.wwy.pojo.UserInfo;

import java.util.List;

public interface UserInfoService {
    List<UserInfo> getUserInfo(String userId);

    void updateUserInfo(UserInfo userInfo);
    
    void updateUserAvatar(int userId, String avatarUrl);
}
