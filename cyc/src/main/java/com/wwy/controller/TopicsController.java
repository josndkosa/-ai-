package com.wwy.controller;


import com.wwy.pojo.Topics;
import com.wwy.service.TopicsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class TopicsController {
    @Autowired
    private TopicsService topicsService;
    //ai出题，根据前段传入的题目类型// 1:单选，2 判断，3：填空 和章节ID 返回题目和答案
    @PostMapping("/topics")
    public List<Topics> createQuestion(@RequestBody Topics topic){
        return topicsService.createQuestion(topic);
    }
}
