package com.wwy.service;

import com.wwy.pojo.TbChapters;
import com.wwy.result.BooksResult;

import java.util.List;

public interface TbBooksService {

    /**
     * 书籍列表
     * @return
     */
    List<BooksResult> getAllBooks();

    /**
     * 章节列表
     * @param courseId
     * @return
     */
   List<TbChapters> getChapter(String courseId);

    /**
     * 收藏书籍
     * @param userId
     * @param bookId
     * @return
     */
   Integer collect(Long userId, Long bookId);
}
