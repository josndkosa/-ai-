package com.wwy.service.impl;

import com.wwy.mapper.LoginMapper;
import com.wwy.common.Result;
import com.wwy.pojo.UserInfo;
import com.wwy.pojo.Users;
import com.wwy.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LoginServiceimpl implements LoginService {
    @Autowired
    private LoginMapper loginMapper;

    @Override
    public Users login(Users user) {
        return loginMapper.login(user);
    }

    @Override
    public boolean updateLastLogin(Users user) {
        try {
            return loginMapper.updateLastLogin(user) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean register(Users user, UserInfo userInfo) {
        try {
            // 插入用户信息到 users 表
            loginMapper.insertUser(user);

            // 获取刚插入用户的 ID
            Integer userId = user.getUserId(); // 假设 userId 是自增主键
            if (userId == null) {
                throw new RuntimeException("用户ID为空，注册失败");
            }

            // 插入用户详细信息到 user_info 表
            userInfo.setUserId(userId);
            loginMapper.insertUserInfo(userInfo);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
