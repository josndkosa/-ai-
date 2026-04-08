package com.ecstudy.modules.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecstudy.modules.sys.entity.ExternalUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 外部用户映射Mapper接口
 */
@Mapper
public interface ExternalUserMapper extends BaseMapper<ExternalUser> {

    /**
     * 根据外部用户ID和系统代码查询映射关系
     * @param externalUserId 外部用户ID
     * @param systemCode 系统代码
     * @return 映射关系
     */
    @Select("SELECT * FROM sys_external_user WHERE external_user_id = #{externalUserId} AND system_code = #{systemCode} AND enabled = 1")
    ExternalUser findByExternalUserIdAndSystemCode(@Param("externalUserId") Integer externalUserId, @Param("systemCode") String systemCode);
} 