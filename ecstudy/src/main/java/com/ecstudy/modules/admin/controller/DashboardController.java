package com.ecstudy.modules.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Created by admin
 */
@Controller
public class DashboardController {

    @RequestMapping("/dashboard")
    public String dashboard() {
        return "/dashboard";
    }

}
