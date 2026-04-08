package com.ecstudy.modules.admin.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecstudy.common.constants.DelFlag;
import com.ecstudy.common.dto.SelectDto;
import com.ecstudy.common.web.BaseController;
import com.ecstudy.modules.sys.entity.Dict;
import com.ecstudy.modules.sys.service.DictService;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Created by admin
 */
@RestController
@RequestMapping(value = "/admin/select", name = "字典操作")
public class _SelectController extends BaseController {

    private final DictService dictService;

    @Autowired
    public _SelectController(DictService dictService){
        this.dictService = dictService;
    }


    /**
     * 字典列表
     *
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "dictType")
    public JSONObject dictType() {
        JSONObject retJson = new JSONObject();
        LambdaQueryWrapper<Dict> lqw = new LambdaQueryWrapper<>();
        lqw.eq(Dict::getDelFlag, DelFlag.NORMAL);
        List<Dict> dictList = dictService.list(lqw);
        List<SelectDto> selectDtoList = Lists.newArrayList();
        SelectDto dto = null;
        List<String> list = Lists.newArrayList();
        for (Dict temp : dictList) {
            if (!list.contains(temp.getType())) {
                dto = new SelectDto();
                dto.setLabel(temp.getDescription());
                dto.setValue(temp.getType());
                selectDtoList.add(dto);
                list.add(temp.getType());
            }
        }

        retJson.put("statusCode", 200);
        retJson.put("data", selectDtoList);

        return retJson;
    }
}
