package com.wwy.service.impl;

import com.wwy.mapper.TbBooksMapper;
import com.wwy.common.IdWorker;
import com.wwy.pojo.TbChapters;
import com.wwy.pojo.TbCollect;
import com.wwy.result.BooksResult;
import com.wwy.service.TbBooksService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TbBooksServiceImpl implements TbBooksService {

    @Autowired
    private TbBooksMapper booksMapper;

    @Override
    public List<BooksResult> getAllBooks() {
        return booksMapper.getAllBooks();
    }

    @Override
    public List<TbChapters> getChapter(String courseId) {
        return booksMapper.getChapter(courseId);
    }

    @Override
    public Integer collect(Long userId, Long bookId) {

        Integer count = booksMapper.delCollect(userId, bookId);

        // 如果count=0，那么就表示应该收藏
        if (count == 0) {
            TbCollect collect = new TbCollect();
            collect.setId(IdWorker.getId());
            collect.setUserId(userId);
            collect.setBookId(bookId);
            collect.setDelFlag("0");
            count = booksMapper.addCollect(collect);
        }

        return count;
    }
}
