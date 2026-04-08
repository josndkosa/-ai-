package com.ecstudy.modules.sys.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecstudy.common.constants.DelFlag;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.result.ResultCode;
import com.ecstudy.common.service.AjaxPage;
import com.ecstudy.common.service.Page;
import com.ecstudy.common.util.StringUtils;
import com.ecstudy.common.web.BaseController;
import com.ecstudy.modules.sys.entity.Menu;
import com.ecstudy.modules.sys.entity.Role;
import com.ecstudy.modules.sys.entity.RoleMenu;
import com.ecstudy.modules.sys.service.MenuService;
import com.ecstudy.modules.sys.service.RoleMenuService;
import com.ecstudy.modules.sys.service.RoleService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Map;

/**
 * Created by admin
 */
@RestController
@RequestMapping(value = "/admin/role", name = "角色操作")
public class _RoleController extends BaseController {


    private final RoleService roleService;

    private final MenuService menuService;

    private final RoleMenuService roleMenuService;

    @Autowired
    public _RoleController(RoleService roleService, MenuService menuService, RoleMenuService roleMenuService) {
        this.roleService = roleService;
        this.menuService = menuService;
        this.roleMenuService = roleMenuService;
    }

    @RequestMapping(value = "", method = RequestMethod.GET)
    public ModelAndView init() {
        ModelAndView result = new ModelAndView("/sys/role/list");
        return result;
    }

    @RequestMapping(value = "list", method = RequestMethod.POST)
    public JSONObject list(@ModelAttribute Role role, HttpServletRequest request, HttpServletResponse response) {
        Page<Role> page = roleService.findPage(new AjaxPage<>(request, response), role);
        return renderJson(page);
    }

    @RequestMapping(value = "form", method = RequestMethod.GET)
    public ModelAndView form(Long id) {
        ModelAndView result = new ModelAndView("/sys/role/form");

        Role role;
        if (id != null) {
            role = roleService.getById(id);
        } else {
            role = new Role();
        }

        result.addObject("role", role);
        return result;
    }

    @RequestMapping(value = "save", method = RequestMethod.POST)
    public Result save(@ModelAttribute Role role) {
        roleService.save(role);
        return renderJson(ResultCode.SUCCESS, role);
    }


    @RequestMapping(value = "delete", method = RequestMethod.GET)
    public Result delete(String ids) {
        if (StringUtils.isBlank(ids)) {
            return renderJson(ResultCode.FAIL);
        }
        roleService.removeBatchByIds(idsToList(ids));
        return renderJson(ResultCode.SUCCESS);
    }

    @RequestMapping(value = "auth")
    public ModelAndView auth(@ModelAttribute Role role) {

        ModelAndView result = new ModelAndView("/sys/role/roleAuth");

        Role entity = roleService.getById(role.getId());

        result.addObject("role", entity);

        List<Menu> menuList = menuService.findAllMenu();
        List<Map<String, Object>> mapList = Lists.newArrayList();
        for (int i = 0; i < menuList.size(); i++) {
            Menu e = menuList.get(i);
            Map<String, Object> map = Maps.newHashMap();
            map.put("id", e.getId());
            if (e.getParentId() != null) {
                map.put("pId", e.getParentId());
            } else {
                map.put("pId", "0");
            }

            map.put("name", e.getName());
            mapList.add(map);
        }

        RoleMenu condition = new RoleMenu();
        condition.setRoleId(role.getId());
        condition.setDelFlag(DelFlag.NORMAL);

        LambdaQueryWrapper<RoleMenu> lqw = new LambdaQueryWrapper<>();
        lqw.eq(RoleMenu::getRoleId, role.getId());
        lqw.eq(RoleMenu::getDelFlag, DelFlag.NORMAL);
        List<RoleMenu> roleMenuList = roleMenuService.list(lqw);

        List<Long> menuIdList = Lists.newArrayList();
        for (RoleMenu roleMenu : roleMenuList) {
            menuIdList.add(roleMenu.getMenuId());
        }
        result.addObject("menuIds", StringUtils.join(menuIdList, ","));
        result.addObject("menuList", JSONObject.toJSONString(mapList));
        return result;
    }

    @RequestMapping(value = "saveAuth")
    public Result saveAuth(@ModelAttribute Role role, HttpServletRequest request) {

        if(StringUtils.isNoneBlank(request.getParameter("menuIds"))) {
            role.set("menuIds", request.getParameter("menuIds"));
        }

        roleService.saveRoleAuth(role);

        return renderJson(ResultCode.SUCCESS);
    }
}
