package com.wwy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wwy.pojo.Interview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface InterviewMapper extends BaseMapper<Interview> {
    
    @Select("SELECT * FROM interview WHERE status = 0 ORDER BY create_time DESC LIMIT 1")
    Interview findLatestUnfinished();
} 