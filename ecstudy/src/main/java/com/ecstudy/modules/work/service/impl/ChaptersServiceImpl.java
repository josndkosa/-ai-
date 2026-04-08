package com.ecstudy.modules.work.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecstudy.common.constants.DelFlag;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.result.ResultCode;
import com.ecstudy.common.service.Page;
import com.ecstudy.common.util.IdWorker;
import com.ecstudy.common.util.UserInfoUtil;
import com.ecstudy.modules.work.entity.TbChapters;
import com.ecstudy.modules.work.mapper.TbChaptersMapper;
import com.ecstudy.modules.work.param.ChaptersListParam;
import com.ecstudy.modules.work.service.TbChaptersService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@Transactional(readOnly = false)
public class ChaptersServiceImpl extends ServiceImpl<TbChaptersMapper, TbChapters> implements TbChaptersService {


    private final TbChaptersMapper chaptersMapper;

    @Autowired
    public ChaptersServiceImpl(TbChaptersMapper chaptersMapper){
        this.chaptersMapper = chaptersMapper;
    }

    @Override
    public Page<TbChapters> findPage(Page<TbChapters> page, ChaptersListParam param) {
        PageHelper.startPage(page.getPageNo(), page.getPageSize());
        Long bookId = param.getBookId();
        PageInfo<TbChapters> pageInfo = new PageInfo<>(chaptersMapper.getChaptersList(bookId));
        page.setCount(pageInfo.getTotal());
        page.setList(pageInfo.getList());
        return page;
    }
    @Override
    public Result saveChapter(TbChapters param) {
        Result result = new Result();
        Long id = param.getId();
        String userId = UserInfoUtil.getUserInfo().getId().toString();
        int res = 0;
        Date now = new Date();

        if (id == null) {
            param.setId(IdWorker.getId());
            param.setCreateBy(userId);
            param.setCreateDate(now);
            param.setUpdateDate(now);
            param.setDelFlag(DelFlag.NORMAL);

            res = baseMapper.insert(param);
        } else {
            param.setUpdateBy(userId);
            param.setUpdateDate(now);

            if (baseMapper.updateById(param) > 0) {
                result.setMsg(ResultCode.SUCCESS.getCode(), "章节信息保存成功");
            } else {
                result.setMsg(ResultCode.FAIL.getCode(), "章节信息保存失败,请刷新后重试");
            }
            return result;
        }
        return result;
    }
    @Override
    public Result deleteChapter(String ids) {
        Result result = new Result();
        if(ids != null) {
            String[] idArr = ids.split(",");
            LambdaUpdateWrapper<TbChapters> wrapper = new LambdaUpdateWrapper<>();
            for(String id : idArr) {
                wrapper.eq(TbChapters::getId, Long.parseLong(id));
                wrapper.set(TbChapters::getDelFlag, DelFlag.NORMAL);
                if(baseMapper.update(wrapper) > 0) {
                    result.setMsg(ResultCode.SUCCESS.getCode(), "章节信息删除成功");
                }else {
                    result.setMsg(ResultCode.FAIL.getCode(), "章节信息删除失败,请刷新后重试");
                }
            }
        }
        return result;

    }


}
