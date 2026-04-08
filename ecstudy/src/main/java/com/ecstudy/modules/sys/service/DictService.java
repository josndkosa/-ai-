package com.ecstudy.modules.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecstudy.common.service.Page;
import com.ecstudy.modules.sys.entity.Dict;

/**
 * 字典管理表Service
 */
public interface DictService extends IService<Dict> {

    /**
     * 根据entity查询数据列表
     * @param page 分页信息
     * @param entity 查询条件
     * @return
     */
    Page<Dict> findPage(Page<Dict> page, Dict entity);

}
