package com.ecstudy.modules.work.controller;

import com.alibaba.fastjson.JSONObject;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.service.AjaxPage;
import com.ecstudy.common.service.Page;
import com.ecstudy.common.web.BaseController;
import com.ecstudy.modules.work.entity.TbChapters;
import com.ecstudy.modules.work.param.ChaptersListParam;
import com.ecstudy.modules.work.service.TbChaptersService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.text.SimpleDateFormat;


@RestController
@RequestMapping(value = "/tcms/chapters", name = "章节管理")
public class ChaptersController extends BaseController {

    @Autowired
    private TbChaptersService chaptersService;

    // 初始化页面
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ModelAndView listInit(@PathVariable("id") Long id) {
        System.out.println(id);
        ModelAndView result = new ModelAndView("/tcms/chapters/list");
        return result;
    }

//    根据前段传入的bookid，查询对应的章节数据库Chapters的信息
    @RequestMapping(value = "/list", method = RequestMethod.POST) // 修改路径以匹配HTML中的请求路径
    public JSONObject contractPage(@ModelAttribute ChaptersListParam param, HttpServletRequest request,
                                   HttpServletResponse response) {
        Page<TbChapters> page = chaptersService.findPage(new AjaxPage<>(request, response), param);
        return renderJson(page);
    }

    @RequestMapping(value = "form", method = RequestMethod.GET)
    public ModelAndView form(Long id) {
        ModelAndView result = new ModelAndView("/tcms/chapters/form");
        TbChapters chapters = new TbChapters();
        if(id != null) {
            chapters = chaptersService.getById(id);
            if(chapters.getCreateDate() != null) {
                // 传一个时间格式的字符串，用于格式化Date数据："yyyy-MM-dd HH:mm:ss"
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String createDateStr = sdf.format(chapters.getCreateDate());
                result.addObject("createDateStr", createDateStr);
            }
        }
        result.addObject("chapters", chapters);
        return result;
    }
//    修改，删除

    @RequestMapping(value = "save", method = RequestMethod.POST)
    public Result saveAddress(@ModelAttribute TbChapters chapters) {
        return chaptersService.saveChapter(chapters);
    }

    @RequestMapping(value = "delete", method = RequestMethod.POST)
    public Result deleteAddress(@RequestParam String ids) {
       return chaptersService.deleteChapter(ids);
    }


}