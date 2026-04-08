package com.wwy.mapper;

import com.wwy.pojo.TbChapters;
import com.wwy.pojo.TbCollect;
import com.wwy.result.BooksResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
@Mapper
public interface TbBooksMapper {

    /**
     * 书籍列表
     */
    List<BooksResult> getAllBooks();

    List<TbChapters> getChapter(String courseId);

    /**
     * 删除收藏
     * @param userId
     * @param bookId
     * @return
     */
    Integer delCollect(@Param("userId") Long userId, @Param("bookId") Long bookId);

    /**
     * 添加收藏
     * @param collect
     * @return
     */
    Integer addCollect(@Param("collect") TbCollect collect);
}
