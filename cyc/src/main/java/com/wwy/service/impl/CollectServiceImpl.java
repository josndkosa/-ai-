package com.wwy.service.impl;

import com.wwy.mapper.CollectMapper;
import com.wwy.pojo.Collect;
import com.wwy.service.CollectService;
import com.wwy.common.IdWorker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CollectServiceImpl implements CollectService {

    @Autowired
    private CollectMapper collectMapper;

    @Override
    public int addCollect(Long userId, Long bookId) {
        Collect collect = new Collect();
        collect.setId(IdWorker.getId());
        collect.setUserId(userId);
        collect.setBookId(bookId);
        return collectMapper.insert(collect);
    }

    @Override
    public int removeCollect(Long userId, Long bookId) {
        return collectMapper.delete(userId, bookId);
    }

    @Override
    public boolean isCollected(Long userId, Long bookId) {
        Collect collect = collectMapper.selectByUserIdAndBookId(userId, bookId);
        return collect != null;
    }

    @Override
    public List<Collect> getCollectList(Long userId) {
        return collectMapper.selectByUserId(userId);
    }
} 