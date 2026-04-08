package com.ecstudy.modules.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecstudy.modules.sys.entity.Dict;
import com.ecstudy.modules.sys.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查找用户信息
     * @param loginName
     * @return
     */
    User getUserByLoginName(@Param(value = "loginName") String loginName);

    /**
     * 分页列表
     * @param user
     * @return
     */
    List<User> findList(@Param(value = "user") User user);
}
