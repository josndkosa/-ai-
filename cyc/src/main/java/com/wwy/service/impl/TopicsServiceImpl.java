package com.wwy.service.impl;

import com.wwy.mapper.TopicsMapper;
import com.wwy.pojo.Topics;
import com.wwy.service.TopicsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TopicsServiceImpl implements TopicsService {
    @Autowired
    private TopicsMapper topicsMapper;


    @Override
    public List<Topics> createQuestion(Topics topic) {
        return topicsMapper.createQuestion(topic);
    }
}
