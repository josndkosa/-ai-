package com.wwy.mapper;

import com.wwy.pojo.UserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface UserInfoMapper {
//    select * from (select user_id,username,password,role,created_at from users) as t1 left join (select user_id,phone_number,avatar_url,email from user_info) as t2 on t1.user_id=t2.user_id;
//    @Select("select * from (select user_id,username,password,role,created_at from users) as t1 left join (select user_id,name,phone_number,avatar_url,email from user_info) as t2 on t1.user_id=t2.user_id")
    List<UserInfo> getUserInfo(String userId);
//    @Update("update user_info set name=#{name},phone_number=#{phoneNumber},avatar_url=#{avatarUrl},email=#{email} where user_id=#{userId}")
    void updateUserInfo(UserInfo userInfo);
    
    @Update("update user_info set avatar_url=#{avatarUrl} where user_id=#{userId}")
    void updateUserAvatar(@Param("userId") int userId, @Param("avatarUrl") String avatarUrl);
}
