package com.wwy.mapper;

import com.wwy.common.Result;
import com.wwy.pojo.Topics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TopicsMapper {
//    @Select("select * from topics where chapters_id = #{chaptersId} and type = #{type}")
    List<Topics> createQuestion(Topics topic);
}
