package com.wwy.mapper;

import com.wwy.pojo.UserInfo;
import com.wwy.pojo.Users;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface LoginMapper {

//    @Select("SELECT * FROM users WHERE username = #{username} AND password = #{password}")
    Users login(Users user);
//    @Insert("insert into users(username, password, role) values (#{username},#{password},#{role})")

    @Options(useGeneratedKeys = true, keyProperty = "userId")
    void insertUser(Users user);

    void insertUserInfo(UserInfo userInfo);
    
   
    int updateLastLogin(Users user);
}
