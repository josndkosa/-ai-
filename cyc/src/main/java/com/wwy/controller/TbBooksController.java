package com.wwy.controller;

import com.wwy.common.Result;
import com.wwy.service.TbBooksService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/course")
@CrossOrigin(origins = "*")
public class TbBooksController {

    @Autowired
    private TbBooksService bookService;

    // 查询所有书籍基础信息
    @GetMapping("/all")
    public Result getAllCourses() {
        return Result.success(bookService.getAllBooks());
    }

    // 拿到课程章节信息
    @GetMapping("/chapter")
    public Result getChapter(String courseId) {
        return Result.success(bookService.getChapter(courseId));
    }

    /**
     * 收藏
     * @param bookId
     * @return
     */
    @GetMapping("/collect/{bookId}")
    public Result collect(@RequestHeader("userId") Long userId, @PathVariable(name = "bookId") Long bookId) {
        Integer count = bookService.collect(userId, bookId);
        return Result.success(count);
    }
}
