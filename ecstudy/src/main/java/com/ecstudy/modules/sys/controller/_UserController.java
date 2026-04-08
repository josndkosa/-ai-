package com.ecstudy.modules.sys.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ecstudy.common.constants.DisabledStatus;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.result.ResultCode;
import com.ecstudy.common.service.AjaxPage;
import com.ecstudy.common.service.Page;
import com.ecstudy.common.util.IdWorker;
import com.ecstudy.common.util.StringUtils;
import com.ecstudy.common.web.BaseController;
import com.ecstudy.modules.sys.entity.Role;
import com.ecstudy.modules.sys.entity.User;
import com.ecstudy.modules.sys.entity.UserRole;
import com.ecstudy.modules.sys.service.RoleService;
import com.ecstudy.modules.sys.service.UserRoleService;
import com.ecstudy.modules.sys.service.UserService;
import com.google.common.collect.Lists;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;
import com.ecstudy.common.util.UserInfoUtil;

import java.util.List;

/**
 * Created by admin
 */
@RestController
@RequestMapping(value = "/admin/user", name = "用户操作")
public class _UserController extends BaseController {

    private final RoleService roleService;

    private final UserRoleService userRoleService;

    private final UserService userService;
    
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public _UserController(RoleService roleService, UserRoleService userRoleService, UserService userService, PasswordEncoder passwordEncoder) {
        this.roleService = roleService;
        this.userRoleService = userRoleService;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }
    
    @RequestMapping(value = "", method = RequestMethod.GET)
    public ModelAndView init() {
        ModelAndView result = new ModelAndView("/sys/user/list");
        return result;
    }
    
    @RequestMapping(value = "list", method = RequestMethod.POST)
    public JSONObject list(@ModelAttribute User user, HttpServletRequest request, HttpServletResponse response) {
        Page<User> page = userService.findPage(new AjaxPage<>(request, response), user);
        return renderJson(page);
    }

    @RequestMapping(value = "form", method = RequestMethod.GET)
    public ModelAndView form(Long id, String type) {
        ModelAndView result = new ModelAndView("/sys/user/form");

        List<Long> roleIds = Lists.newArrayList();

        User user;
        if (id != null) {
            user = userService.getById(id);
            LambdaQueryWrapper<UserRole> lqw = new LambdaQueryWrapper<>();
            lqw.eq(UserRole::getUserId, id);
            List<UserRole> userRoleList = userRoleService.list(lqw);
            for (UserRole dto : userRoleList) {
                roleIds.add(dto.getRoleId());
            }

        } else {
            user = new User();
        }

        LambdaQueryWrapper<Role> lqwR = new LambdaQueryWrapper<>();
        lqwR.eq(Role::getDisabled, DisabledStatus.ENABLED);
        List<Role> roleList = roleService.list(lqwR);

        user.set("roleIds", roleIds);
        result.addObject("style", type);

        result.addObject("roleList", roleList);
        result.addObject("user", user);
        return result;
    }

    @RequestMapping(value = "save", method = RequestMethod.POST)
    public Result save(@ModelAttribute User user, Long[] roleIds) {
    	if (user.getId() == null) {
    		user.setId(IdWorker.getId());
    	}

        if (StringUtils.isNoneBlank(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        return userService.saveUser(user, roleIds);
    }


    @RequestMapping(value = "delete", method = RequestMethod.GET)
    public Result delete(String ids) {
        if (StringUtils.isBlank(ids)) {
            return renderJson(ResultCode.FAIL);
        }
        userService.deleteUser(ids);
        return renderJson(ResultCode.SUCCESS);
    }
    
    @RequestMapping(value = "initChangePwd", method = RequestMethod.GET)
    public ModelAndView initChangePwd() {
        ModelAndView result = new ModelAndView("/sys/user/changePwd");
        return result;
    }
    
    @RequestMapping(value = "changePwd", method = RequestMethod.POST)
    public Result changePwd(String newPwd, String oldPwd) {
    	User user = UserInfoUtil.getUserInfo();
    	if (user != null) {
            if (StringUtils.isBlank(oldPwd) || StringUtils.isBlank(newPwd)) {
                return renderJson(ResultCode.OLD_PWD_EMPTY);
            }
            if (!passwordEncoder.matches(oldPwd, user.getPassword())) {
                return renderJson(ResultCode.OLD_PWD_ERROR);
            }
            LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
            wrapper.set(User::getPassword, passwordEncoder.encode(newPwd));
            wrapper.eq(User::getId, user.getId());
            userService.update(wrapper);
            return renderJson(ResultCode.SUCCESS);
    	}
        return renderJson(ResultCode.FAIL);
    }
}
