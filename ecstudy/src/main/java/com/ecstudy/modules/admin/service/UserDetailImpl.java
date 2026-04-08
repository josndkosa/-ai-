package com.ecstudy.modules.admin.service;

import com.ecstudy.modules.admin.entity.MyUserDetail;
import com.ecstudy.modules.sys.entity.User;
import com.ecstudy.modules.sys.mapper.UserMapper;
import com.ecstudy.modules.sys.mapper.UserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
public class UserDetailImpl implements UserDetailsService {

    private final UserMapper userMapper;

    private final UserRoleMapper userRoleMapper;

    @Autowired
    public UserDetailImpl(UserMapper userMapper, UserRoleMapper userRoleMapper){
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
    }

    /**
     * 自定义登录逻辑
     * @param username the username identifying the user whose data is required.
     * @return
     * @throws UsernameNotFoundException
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        User user= userMapper.getUserByLoginName(username);

        if (user == null) {
            throw new UsernameNotFoundException("用户名不存在");
        }
        /**
         * 密码比较：
         * 数据存的必须是加密的
         * 如果匹配成功，直接返回UserDetails
         * 此处模拟根据用户名，取出数据库加密密码
         */
        String encode = user.getPassword();
        String roles = userRoleMapper.getUserRole(user.getId());
        return new MyUserDetail(username, encode, user.getId(),user.getName(),
                /**
                 * 添加角色：该角色表示从数据获取而来
                 * 如果有多个角色，用逗号隔开
                 */
                AuthorityUtils.commaSeparatedStringToAuthorityList(roles));
    }
}
