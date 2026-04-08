package com.wwy.service.impl;

import com.wwy.entity.Job;
import com.wwy.mapper.JobMapper;
import com.wwy.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobServiceImpl implements JobService {
    @Autowired
    private JobMapper jobMapper;

    @Override
    public void addJob(Job job) {
        jobMapper.insert(job);
    }

    @Override
    public List<Job> getAllJobs() {
        return jobMapper.selectList(null);
    }
} 