package com.wwy.mapper;

import com.wwy.pojo.Collect;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CollectMapper {
    int insert(Collect collect);
    int delete(@Param("userId") Long userId, @Param("bookId") Long bookId);
    Collect selectByUserIdAndBookId(@Param("userId") Long userId, @Param("bookId") Long bookId);
    List<Collect> selectByUserId(@Param("userId") Long userId);
} 