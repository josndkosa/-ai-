package com.ecstudy.modules.work.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecstudy.modules.work.entity.TbBooks;
import com.ecstudy.modules.work.param.BooksListParam;
import com.ecstudy.modules.work.result.BooksListResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TbBooksMapper extends BaseMapper<TbBooks> {

    /**
     * 分页查询书籍列表
     * @param param
     * @return
     */
    List<BooksListResult> getBookList(@Param("param") BooksListParam param);
}