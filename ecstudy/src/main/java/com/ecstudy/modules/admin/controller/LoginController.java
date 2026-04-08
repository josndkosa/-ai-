package com.ecstudy.modules.admin.controller;

import com.ecstudy.common.util.UserInfoUtil;
import com.ecstudy.common.web.BaseController;
import com.ecstudy.modules.sys.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.Collection;

@Controller
public class LoginController extends BaseController {

    @RequestMapping(value = {"/login"})
    public String login(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            @RequestParam(required = false) String expired,
            Model model
    ){

        // 检查用户是否已登录
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() &&
                !auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ANONYMOUS"))) {
            return "redirect:/"; // 已登录用户重定向到首页
        }

        if (error != null) {
            model.addAttribute("loginError", "Invalid credentials");
        }
        if (logout != null) {
            model.addAttribute("loginError", "Logged out successfully");
        }
        if (expired != null) {
            model.addAttribute("loginError", "Session expired");
        }
        return "/login";
    }

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public ModelAndView toIndex(){
        // 检查用户是否已登录
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth != null && auth.isAuthenticated() &&
                !auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ANONYMOUS")))) {
            ModelAndView view = new ModelAndView("redirect:/login");
            return view;
        }
        
        // 获取用户角色
        Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
        boolean isAdmin = authorities.stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                
        // 根据角色决定跳转到哪个页面
        ModelAndView view;
        if (isAdmin) {
            // 管理员不做限制，进入默认首页
            view = new ModelAndView("index");
        } else {
            // 学生角色直接跳转到面试数据管理
            view = new ModelAndView("redirect:/tcms/interviewSession/list");
        }
        
        User user = UserInfoUtil.getUserInfo();
        view.addObject("user", user);
        return view;
    }

    @RequestMapping(value = "/error", method = RequestMethod.POST)
    public ModelAndView error(){
        ModelAndView view = new ModelAndView("oauth2Failure");
        return view;
    }
}
