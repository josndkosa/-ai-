package com.ecstudy.modules.work.controller;

import com.alibaba.fastjson.JSONObject;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.service.AjaxPage;
import com.ecstudy.common.service.Page;
import com.ecstudy.common.util.DictUtils;
import com.ecstudy.common.web.BaseController;
import com.ecstudy.modules.sys.entity.Dict;
import com.ecstudy.modules.work.entity.TbBooks;
import com.ecstudy.modules.work.param.BooksListParam;
import com.ecstudy.modules.work.result.BooksListResult;
import com.ecstudy.modules.work.service.TbBooksService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.text.SimpleDateFormat;
import java.util.List;


@RestController
@RequestMapping(value = "/tcms/book", name = "书籍信息")
public class BookController extends BaseController {

    private final TbBooksService booksService;

    @Autowired
    public BookController(TbBooksService booksService){
        this.booksService = booksService;
    }

    // 初始化页面
    @RequestMapping(value = "", method = RequestMethod.GET)
    public ModelAndView listInit() {
        ModelAndView result = new ModelAndView("/tcms/book/list");
        return result;
    }

    // 查询所有书籍
    @RequestMapping(value = "list", method = RequestMethod.POST)
    public JSONObject contractPage(@ModelAttribute BooksListParam param, HttpServletRequest request,
                                   HttpServletResponse response) {
        // 创建分页对象，会从request中获取分页参数
        AjaxPage<BooksListResult> ajaxPage = new AjaxPage<>(request, response);
        
        // 确保分页参数正确
        Page<BooksListResult> page = booksService.findPage(ajaxPage, param);
        
        // 记录日志
        logger.debug("分页查询书籍，总数：{}, 当前页数据：{}", page.getCount(), page.getList().size());
        
        return renderJson(page);
    }

    // 初始化页面
    @RequestMapping(value = "form", method = RequestMethod.GET)
    public ModelAndView form(Long id) {
        ModelAndView result = new ModelAndView("/tcms/book/form");
        TbBooks book = new TbBooks();
        if (id != null) {
            book = booksService.getById(id);
            if (book.getPublicationDate() != null) {
                // 传一个时间格式的字符串，用于格式化Date数据："yyyy-MM-dd HH:mm:ss"
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String publicationDateStr = sdf.format(book.getPublicationDate());
                result.addObject("publicationDateStr", publicationDateStr);
            }
        }

        // 书籍类型
        List<Dict> dictList = DictUtils.getDictList("genre");

        result.addObject("book", book);
        result.addObject("dictList", dictList);
        return result;
    }

    @RequestMapping(value = "save", method = RequestMethod.POST)
    public Result saveAddress(@ModelAttribute TbBooks book) {
        return booksService.saveBook(book);
    }

    @RequestMapping(value = "delete", method = RequestMethod.POST)
    public Result deleteAddress(@RequestParam String ids) {
        return booksService.deleteBook(ids);
    }
}