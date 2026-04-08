package com.ecstudy.modules.work.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ecstudy.common.constants.DelFlag;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.result.ResultCode;
import com.ecstudy.common.service.Page;
import com.ecstudy.common.util.IdWorker;
import com.ecstudy.common.util.UserInfoUtil;
import com.ecstudy.modules.work.param.BooksListParam;
import com.ecstudy.modules.work.result.BooksListResult;
import com.ecstudy.modules.work.service.TbBooksService;
import com.ecstudy.modules.work.entity.TbBooks;
import com.ecstudy.modules.work.mapper.TbBooksMapper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Date;
import java.util.List;

@Service
@Transactional(readOnly = false)
public class TbBooksServiceImpl extends ServiceImpl<TbBooksMapper, TbBooks> implements TbBooksService {

    /**
     * 分页查询书籍列表
     * @param page 分页对象
     * @param param 查询参数
     * @return 分页结果
     */
    @Override
    public Page<BooksListResult> findPage(Page<BooksListResult> page, BooksListParam param) {
        // 执行查询获取所有数据
        List<BooksListResult> allList = baseMapper.getBookList(param);
        
        // 获取总记录数
        int total = allList.size();
        
        // 手动实现分页逻辑
        int pageSize = page.getPageSize();
        int pageNo = page.getPageNo();
        
        // 计算起始索引和结束索引
        int fromIndex = (pageNo - 1) * pageSize;
        if (fromIndex >= total) {
            // 如果起始索引超出范围，返回空列表
            page.setList(List.of());
            page.setCount(total);
            return page;
        }
        
        // 计算结束索引，确保不超出列表大小
        int toIndex = Math.min(fromIndex + pageSize, total);
        
        // 截取当前页数据
        List<BooksListResult> pageData = allList.subList(fromIndex, toIndex);
        
        // 设置分页结果
        page.setCount(total);
        page.setList(pageData);
        
        return page;
    }

    /**
     * 添加书籍
     * @param param
     * @return
     */
    @Override
    public Result saveBook(TbBooks param) {
        Result result = new Result();
        Long id = param.getId();
        String userId = UserInfoUtil.getUserInfo().getId().toString();
        int res = 0;
        Date now = new Date();
        if(id == null) {//add
            param.setId(IdWorker.getId());
            param.setCreateBy(userId);
            param.setCreateDate(now);
            param.setUpdateDate(now);
            param.setDelFlag(DelFlag.NORMAL);
            res = baseMapper.insert(param);
        }else {//update
            param.setUpdateBy(userId);
            param.setUpdateDate(now);
            res = baseMapper.updateById(param);
        }
        if(res > 0) {
            result.setMsg(ResultCode.SUCCESS.getCode(), "书籍信息保存成功");
        }else {
            result.setMsg(ResultCode.FAIL.getCode(), "书籍信息保存失败,请刷新后重试");
        }
        return result;
    }

    @Override
    public Result deleteBook(String ids) {
        Result result = new Result();
        if(ids != null) {
            String[] idArr = ids.split(",");
            LambdaUpdateWrapper<TbBooks> wrapper = new LambdaUpdateWrapper<>();
            for(String id : idArr) {
                wrapper.set(TbBooks::getDelFlag, DelFlag.DELETE);
                wrapper.eq(TbBooks::getId, Long.parseLong(id));

                if(baseMapper.update(wrapper) > 0) {
                    result.setMsg(ResultCode.SUCCESS.getCode(), "书籍信息删除成功");
                }else {
                    result.setMsg(ResultCode.FAIL.getCode(), "书籍信息删除失败,请刷新后重试");
                }
            }
        }
        return result;
    }
}





