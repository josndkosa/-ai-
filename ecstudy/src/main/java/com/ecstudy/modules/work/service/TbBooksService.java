package com.ecstudy.modules.work.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.service.Page;
import com.ecstudy.modules.work.entity.TbBooks;
import com.ecstudy.modules.work.param.BooksListParam;
import com.ecstudy.modules.work.result.BooksListResult;

public interface TbBooksService extends IService<TbBooks> {


    /**
     * 分页查询书籍列表
     * @param page 分页对象
     * @param param 查询参数
     * @return 分页结果
     */
    Page<BooksListResult> findPage(Page<BooksListResult> page, BooksListParam param);

    /**
     * 保存书籍
     * @param books
     * @return
     */
    Result saveBook(TbBooks books);

    /**
     * 删除书籍
     * @param ids
     * @return
     */
    Result deleteBook(String ids);

}