package com.ecstudy.modules.sys.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.result.ResultCode;
import com.ecstudy.common.service.AjaxPage;
import com.ecstudy.common.service.Page;
import com.ecstudy.common.util.StringUtils;
import com.ecstudy.common.web.BaseController;
import com.ecstudy.modules.sys.entity.ExternalUser;
import com.ecstudy.modules.sys.entity.Role;
import com.ecstudy.modules.sys.service.ExternalUserService;
import com.ecstudy.modules.sys.service.RoleService;
import com.ecstudy.modules.work.entity.Users;
import com.ecstudy.modules.work.service.UsersService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Map;

/**
 * 外部用户映射控制器
 */
@RestController
@RequestMapping(value = "/admin/externaluser", name = "外部用户管理")
public class ExternalUserController extends BaseController {

    private final ExternalUserService externalUserService;
    private final RoleService roleService;
    private final UsersService usersService;

    @Autowired
    public ExternalUserController(ExternalUserService externalUserService, RoleService roleService, UsersService usersService) {
        this.externalUserService = externalUserService;
        this.roleService = roleService;
        this.usersService = usersService;
    }

    /**
     * 初始化页面
     */
    @RequestMapping(value = "", method = RequestMethod.GET)
    public ModelAndView init() {
        ModelAndView result = new ModelAndView("/sys/externaluser/list");
        return result;
    }

    /**
     * 获取外部用户列表
     */
    @RequestMapping(value = "list", method = RequestMethod.POST)
    public JSONObject list(@ModelAttribute ExternalUser externalUser, HttpServletRequest request, HttpServletResponse response) {
        LambdaQueryWrapper<ExternalUser> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.isNotBlank(externalUser.getExternalUsername())) {
            queryWrapper.like(ExternalUser::getExternalUsername, externalUser.getExternalUsername());
        }
        
        if (StringUtils.isNotBlank(externalUser.getSystemCode())) {
            queryWrapper.eq(ExternalUser::getSystemCode, externalUser.getSystemCode());
        }
        
        if (externalUser.getExternalUserId() != null) {
            queryWrapper.eq(ExternalUser::getExternalUserId, externalUser.getExternalUserId());
        }
        
        Page<ExternalUser> page = new Page<>();
        
        // 修复空值问题，添加默认值
        String pageParam = request.getParameter("page");
        String rowsParam = request.getParameter("rows");
        
        int pageNo = 1; // 默认第1页
        int pageSize = 10; // 默认每页10条
        
        if (StringUtils.isNotBlank(pageParam)) {
            try {
                pageNo = Integer.parseInt(pageParam);
            } catch (NumberFormatException e) {
                // 使用默认值
            }
        }
        
        if (StringUtils.isNotBlank(rowsParam)) {
            try {
                pageSize = Integer.parseInt(rowsParam);
            } catch (NumberFormatException e) {
                // 使用默认值
            }
        }
        
        page.setPageNo(pageNo);
        page.setPageSize(pageSize);
        
        long total = externalUserService.count(queryWrapper);
        queryWrapper.last("LIMIT " + (page.getPageNo() - 1) * page.getPageSize() + "," + page.getPageSize());
        
        List<ExternalUser> list = externalUserService.list(queryWrapper);
        page.setCount(total);
        page.setList(list);
        
        return renderJson(page);
    }

    /**
     * 获取用户列表（用于下拉选择）
     */
    @RequestMapping(value = "userlist", method = RequestMethod.GET)
    public Result getUserList() {
        try {
            List<Users> usersList = usersService.list();
            return new Result().setMsg(ResultCode.SUCCESS.getCode(), "获取用户列表成功", usersList);
        } catch (Exception e) {
            return new Result().setMsg(ResultCode.FAIL.getCode(), "获取用户列表失败: " + e.getMessage(), null);
        }
    }

    /**
     * 显示表单
     */
    @RequestMapping(value = "form", method = RequestMethod.GET)
    public ModelAndView form(Integer externalUserId, String systemCode) {
        ModelAndView result = new ModelAndView("/sys/externaluser/form");
        
        ExternalUser externalUser;
        if (externalUserId != null && StringUtils.isNotBlank(systemCode)) {
            externalUser = externalUserService.getByExternalUserIdAndSystemCode(externalUserId, systemCode);
        } else {
            externalUser = new ExternalUser();
        }
        
        // 获取所有角色
        List<Role> roleList = roleService.list();
        
        // 获取所有用户
        List<Users> usersList = usersService.list();
        
        result.addObject("externalUser", externalUser);
        result.addObject("roleList", roleList);
        result.addObject("usersList", usersList);
        return result;
    }

    /**
     * 保存外部用户映射
     */
    @RequestMapping(value = "save", method = RequestMethod.POST)
    public Result save(Integer externalUserId, String externalUsername, String systemCode, Long[] roleIds) {
        if (externalUserId == null || StringUtils.isBlank(externalUsername) || StringUtils.isBlank(systemCode) || roleIds == null || roleIds.length == 0) {
            return renderJson(ResultCode.FAIL, "参数不完整");
        }
        
        return externalUserService.createOrUpdateMapping(externalUserId, externalUsername, systemCode, roleIds);
    }

    /**
     * 删除外部用户映射
     */
    @RequestMapping(value = "delete", method = RequestMethod.POST)
    public Result delete(Long id) {
        if (id == null) {
            return renderJson(ResultCode.FAIL, "ID不能为空");
        }
        
        boolean result = externalUserService.removeById(id);
        if (result) {
            return renderJson(ResultCode.SUCCESS);
        } else {
            return renderJson(ResultCode.FAIL, "删除失败");
        }
    }
} 