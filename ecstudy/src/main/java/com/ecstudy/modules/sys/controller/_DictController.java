package com.ecstudy.modules.sys.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecstudy.common.constants.DelFlag;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.result.ResultCode;
import com.ecstudy.common.service.AjaxPage;
import com.ecstudy.common.util.DictUtils;
import com.ecstudy.common.util.StringUtils;
import com.ecstudy.common.web.BaseController;
import com.ecstudy.modules.sys.entity.Dict;
import com.ecstudy.modules.sys.service.DictService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by admin
 */
@RestController
@RequestMapping(value = "/admin/dict", name = "字典操作")
public class _DictController extends BaseController {

    private final DictService dictService;

    @Autowired
    public _DictController(DictService dictService){
        this.dictService = dictService;
    }

    @RequestMapping(value = "", method = RequestMethod.GET)
    public ModelAndView init() {
        ModelAndView result = new ModelAndView("/sys/dict/list");
        return result;
    }

    @RequestMapping(value = "list", method = RequestMethod.POST)
    public JSONObject list(@ModelAttribute Dict dict, HttpServletRequest request, HttpServletResponse response) {
        // 获取分页参数
        String startStr = request.getParameter("start");
        String lengthStr = request.getParameter("length");
        String drawStr = request.getParameter("draw");
        
        int start = 0;
        int length = 10;
        int draw = 1;
        
        if (StringUtils.isNotBlank(startStr)) {
            start = Integer.parseInt(startStr);
        }
        if (StringUtils.isNotBlank(lengthStr)) {
            length = Integer.parseInt(lengthStr);
        }
        if (StringUtils.isNotBlank(drawStr)) {
            draw = Integer.parseInt(drawStr);
        }
        
        // 计算当前页码
        int current = start / length + 1;
        
        // 构建查询条件
        QueryWrapper<Dict> queryWrapper = new QueryWrapper<>();
        if (dict.getType() != null && !dict.getType().isEmpty()) {
            queryWrapper.eq("type", dict.getType());
        }
        if (dict.getDescription() != null && !dict.getDescription().isEmpty()) {
            queryWrapper.like("description", dict.getDescription());
        }
        queryWrapper.eq("del_flag", DelFlag.NORMAL);
        queryWrapper.orderByAsc("type", "sort");
        
        // 使用MyBatis-Plus的分页查询
        Page<Dict> pageParam = new Page<>(current, length);
        Page<Dict> pageResult = dictService.page(pageParam, queryWrapper);
        
        // 记录日志
        logger.debug("分页查询字典，总数：{}, 当前页数据：{}", pageResult.getTotal(), pageResult.getRecords().size());
        
        // 构建符合DataTables格式的返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("draw", draw);
        result.put("recordsTotal", pageResult.getTotal());
        result.put("recordsFiltered", pageResult.getTotal());
        result.put("data", pageResult.getRecords());
        
        return new JSONObject(result);
    }

    @RequestMapping(value = "form", method = RequestMethod.GET)
    public ModelAndView form(Long id, Long parentId) {
        ModelAndView result = new ModelAndView("/sys/dict/form");

        Dict dict;
        if (id != null) {
            dict = dictService.getById(id);
        } else if (parentId != null) {
            dict = dictService.getById(parentId);
            dict.setId(null);
            dict.setSort(dict.getSort() + 10);
            dict.setValue("");
            dict.setLabel("");
        } else {
            dict = new Dict();
            dict.setSort(10);
        }
        LambdaQueryWrapper<Dict> lqw = new LambdaQueryWrapper<>();
        lqw.eq(Dict::getDelFlag, DelFlag.NORMAL);
        List<Dict> list = dictService.list(lqw);
        result.addObject("list", list);
        result.addObject("dict", dict);
        return result;
    }

    @RequestMapping(value = "save", method = RequestMethod.POST)
    public Result save(@ModelAttribute Dict dict) {
        if (dict.getId() == null) {
        dictService.save(dict);
        } else {
            dictService.updateById(dict);
        }
        DictUtils.refreshDictList();
        return renderJson(ResultCode.SUCCESS, dict);
    }


    @RequestMapping(value = "delete", method = RequestMethod.GET)
    public Result delete(String ids) {
        if (StringUtils.isBlank(ids)) {
            return renderJson(ResultCode.FAIL);
        }
        dictService.removeBatchByIds(idsToList(ids));
        DictUtils.refreshDictList();
        return renderJson(ResultCode.SUCCESS);
    }

    // 新增：按类型获取字典项（前端下拉专用）...
    @RequestMapping(value = "typeList", method = RequestMethod.GET)
    public List<JSONObject> typeList(String type) {
        List<Dict> dicts = DictUtils.getDictList(type);
        List<JSONObject> result = new java.util.ArrayList<>();
        for (Dict d : dicts) {
            JSONObject obj = new JSONObject();
            obj.put("value", d.getValue());
            obj.put("label", d.getLabel());
            result.add(obj);
        }
        return result;
    }

}
