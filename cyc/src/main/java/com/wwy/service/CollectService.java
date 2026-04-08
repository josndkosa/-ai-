package com.wwy.service;

import com.wwy.pojo.Collect;
import java.util.List;

public interface CollectService {
    int addCollect(Long userId, Long bookId);
    int removeCollect(Long userId, Long bookId);
    boolean isCollected(Long userId, Long bookId);
    List<Collect> getCollectList(Long userId);
} 