package com.ecstudy.modules.work.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.service.Page;
import com.ecstudy.modules.work.entity.TbChapters;
import com.ecstudy.modules.work.param.ChaptersListParam;

public interface TbChaptersService extends IService<TbChapters> {

    Page<TbChapters> findPage(Page<TbChapters> page, ChaptersListParam param);


    Result saveChapter(TbChapters chapters);

    Result deleteChapter(String ids);
}

