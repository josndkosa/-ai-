package com.ecstudy.modules.work.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecstudy.modules.work.entity.TbChapters;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TbChaptersMapper extends BaseMapper<TbChapters> {

     List<TbChapters> getChaptersList(@Param("bookId") Long param);
}
