package com.wwy.service;

import com.wwy.common.Result;
import com.wwy.pojo.UserInfo;
import com.wwy.pojo.Users;

public interface LoginService {
    Users login(Users user);

    boolean updateLastLogin(Users user);
    
    boolean register(Users user, UserInfo userInfo);
}
