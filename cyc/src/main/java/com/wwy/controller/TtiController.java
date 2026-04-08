package com.wwy.controller;


import com.wwy.service.TtiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tti")
@CrossOrigin(origins = "*")
public class TtiController {

    @Autowired
    private TtiService ttiService;

    @GetMapping("/process")
    public String processRequest(@RequestParam String query) {
        try {
            String result =ttiService.processRequest(query);
            System.out.println(result);
            return "http://localhost:8081/imgs/"+result;
        } catch (Exception e) {
            e.printStackTrace();
            return "请求处理失败: " + e.getMessage();
        }
    }
}

