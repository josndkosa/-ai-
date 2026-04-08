package com.wwy.controller;

import com.wwy.entity.Job;
import com.wwy.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/job")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class JobController {
    @Autowired
    private JobService jobService;

    @PostMapping
    public String addJob(@RequestBody Job job) {
        jobService.addJob(job);
        return "{\"code\":0,\"msg\":\"招聘信息添加成功\"}";
    }

    @GetMapping("/list")
    public Map<String, Object> getJobList() {
        List<Job> jobs = jobService.getAllJobs();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("data", jobs);
        return result;
    }
} 