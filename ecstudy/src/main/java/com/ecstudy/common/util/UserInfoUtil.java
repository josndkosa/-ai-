package com.ecstudy.common.util;

import com.ecstudy.modules.admin.entity.MyUserDetail;
import com.ecstudy.modules.sys.entity.User;
import com.ecstudy.modules.sys.service.impl.UserServiceImpl;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class UserInfoUtil {
    public static User getUserInfo(){
        // 获取当前认证对象
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserServiceImpl  userServiceImpl = SpringContextHolder.getBean(UserServiceImpl.class);
        User user = new User();
        // 检查 principal 类型
        if (authentication.getPrincipal() instanceof MyUserDetail) {
            // 若你使用的是自定义UserDetails实现类，可进行强制类型转换
            MyUserDetail userDetails = (MyUserDetail) authentication.getPrincipal();
            user = userServiceImpl.getUserByLoginName(userDetails.getUsername());
        } else if (authentication.getPrincipal() instanceof String) {
            // 未认证时，principal 可能是 "anonymousUser" 字符串
            System.out.println("用户未认证: " + authentication.getPrincipal());
        }

        return user;
    }
}
