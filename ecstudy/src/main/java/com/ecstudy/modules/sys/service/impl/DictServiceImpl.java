package com.ecstudy.modules.sys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecstudy.common.service.Page;
import com.ecstudy.modules.sys.entity.Dict;
import com.ecstudy.modules.sys.mapper.DictMapper;
import com.ecstudy.modules.sys.service.DictService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 字典管理表Service
 */
@Service
@Transactional(readOnly = true)
public class DictServiceImpl extends ServiceImpl<DictMapper, Dict> implements DictService {

    /**
     * 根据entity查询数据列表
     * @param page 分页信息
     * @param entity 查询条件
     * @return
     */
    public Page<Dict> findPage(Page<Dict> page, Dict entity) {

        PageHelper.startPage(page.getPageNo(), page.getPageSize());

        //用PageInfo对结果进行包装
        PageInfo<Dict> pageInfo = new PageInfo<>(baseMapper.findList(entity));

        page.setCount(pageInfo.getTotal());
        page.setList(pageInfo.getList());
        return page;
    }

}
