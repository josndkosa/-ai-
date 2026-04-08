package com.wwy.service;

import com.wwy.entity.Job;
import java.util.List;

public interface JobService {
    void addJob(Job job);
    List<Job> getAllJobs();
} 