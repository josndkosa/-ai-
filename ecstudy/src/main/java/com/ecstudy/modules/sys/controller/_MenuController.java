package com.ecstudy.modules.sys.controller;


import com.ecstudy.common.dto.AuthMenu;
import com.ecstudy.common.dto.WdTree;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.result.ResultCode;
import com.ecstudy.common.util.StringUtils;
import com.ecstudy.common.util.UserInfoUtil;
import com.ecstudy.common.web.BaseController;
import com.ecstudy.modules.sys.entity.Menu;
import com.ecstudy.modules.sys.entity.User;
import com.ecstudy.modules.sys.service.MenuService;
import com.ecstudy.modules.sys.service.UserService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Map;

/**
 * Created by admin
 */
@RestController
@RequestMapping(value = "/admin/menu", name = "菜单操作")
public class _MenuController extends BaseController {

    private final MenuService menuService;

    private final UserService userService;

    @Autowired
    public _MenuController(MenuService menuService, UserService userService) {
        this.menuService = menuService;
        this.userService = userService;
    }

    @RequestMapping(value = "", method = RequestMethod.GET)
    public ModelAndView init() {
        ModelAndView result = new ModelAndView("/sys/menu/list");
        List<Menu> list = Lists.newArrayList();
        List<Menu> sourcelist = menuService.findAllMenu();
        sortList(list, sourcelist, 1L, true);
        result.addObject("list", list);
        return result;
    }

    @RequestMapping(value = "list")
    public List<WdTree> treeData() {
        List<WdTree> treeList = Lists.newArrayList();
        List<Menu> menuList = menuService.getChildren(1L);
        for(Menu menu : menuList) {
            menuList(treeList, menu);
        }
        return treeList;
    }


    @RequestMapping(value = "gridList")
    public List<Menu> treeData(Long parentId, String searchFiled, String searchValue) {

        if (parentId == null) {
            parentId = 1L;
        }

        Menu menu = new Menu();
        menu.setId(parentId);

        if (StringUtils.isNotBlank(searchFiled) && StringUtils.isNoneBlank(searchValue)) {
            menu.set(searchFiled, searchValue);
        }

        List<Menu> menuList = menuService.getChildrenList(menu);
        return menuList;
    }

    private void menuList(List<WdTree> wdTreeList, Menu menu) {
        if (menu != null) {
            WdTree wdTree = new WdTree();
            wdTree.setId(StringUtils.defaultString(menu.getId()));
            wdTree.setText(menu.getName());
            wdTree.setValue(StringUtils.defaultString(menu.getId()));
            wdTree.setImg(menu.getIcon());
            wdTree.setParentnodes(StringUtils.defaultString(menu.getParentId()));
            wdTree.setShowcheck(false);

            List<Menu> childList = menuService.getChildren(menu.getId());
            if (childList.size() > 0) {
                wdTree.setHasChildren(true);
                wdTree.setIsexpand(true);
                for(Menu child : childList) {
                    menuList(wdTree.getChildNodes(), child);
                }
                wdTree.setComplete(false);
            } else {
                wdTree.setHasChildren(false);
                wdTree.setIsexpand(false);
                wdTree.setComplete(true);
            }
            wdTreeList.add(wdTree);

        }
    }

    @RequestMapping(value = "form", method = RequestMethod.GET)
    public ModelAndView form(Long id, Long parentId) {
        ModelAndView result = new ModelAndView("/sys/menu/form");

        Menu menu;
        if (id != null) {
            menu = menuService.getById(id);
            Menu parent = menuService.getMenu(menu.getParentId());
            menu.setParentId(parent.getId());
            menu.set("parentName", parent.getName());
        } else {
            menu = new Menu();

            if (parentId != null) {
                Menu parent = menuService.getById(parentId);
                if (parent != null) {
                    menu.setParentId(parent.getId());
                    menu.set("parentName", parent.getName());
                }
            }
         }

        result.addObject("menu", menu);
        return result;
    }

    @RequestMapping(value = "save", method = RequestMethod.POST)
    public Result save(@ModelAttribute Menu menu) {
        if (StringUtils.isNoneBlank(menu.getIcon()) && !StringUtils.contains(menu.getIcon(), "fa ")) {
            menu.setIcon("fa " + menu.getIcon());
        }
        if (menu.getId() == null) {
        menuService.save(menu);
        } else {
            menuService.updateById(menu);
        }
        return renderJson(ResultCode.SUCCESS, menu);
    }


    @RequestMapping(value = "delete", method = RequestMethod.POST)
    public Result delete(String ids) {
        if (StringUtils.isBlank(ids)) {
            return renderJson(ResultCode.FAIL);
        }
        menuService.removeBatchByIds(idsToList(ids));
        return renderJson(ResultCode.SUCCESS);
    }


    /**
     * isShowHide是否显示隐藏菜单
     *
     * @param extId
     * @param isShowHide
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "treeData")
    public List<Map<String, Object>> treeData(@RequestParam(required = false) String extId,
                                              @RequestParam(required = false) String isShowHide, HttpServletResponse response) {
        List<Map<String, Object>> mapList = Lists.newArrayList();
        List<Menu> list = menuService.findAllMenu();
        for (int i = 0; i < list.size(); i++) {
            Menu e = list.get(i);
            if (StringUtils.isBlank(extId) || (extId != null && !extId.equals(e.getId())
                    && e.getParentIds().indexOf("," + extId + ",") == -1)) {
                if (isShowHide != null && isShowHide.equals("0") && e.getIsShow().equals("0")) {
                    continue;
                }
                Map<String, Object> map = Maps.newHashMap();
                map.put("id", e.getId());
                map.put("pId", e.getParentId());
                map.put("name", e.getName());
                mapList.add(map);
            }
        }
        return mapList;
    }


    @RequestMapping(value = "authMenu")
    public Result treeAuthMenu() {

        String loginName = UserInfoUtil.getUserInfo().getLoginName();
        if (StringUtils.isEmpty(loginName)) {
            return renderJson(ResultCode.FAIL);
        }

        User user = userService.getUserByLoginName(loginName);

        if (user != null) {
            List<Menu> list = menuService.findMenuByUserId(user.getId());

            List<AuthMenu> authMenuList = Lists.newArrayList();
            List<Menu> menuList = getChildren( list, 1L);


            for(Menu menu : menuList) {
                menuList(authMenuList, list, menu);
            }
            return renderJson(ResultCode.SUCCESS, authMenuList);
        }
        return renderJson(ResultCode.FAIL);
    }

    private void menuList( List<AuthMenu> authMenuList, List<Menu> menuList,  Menu menu) {

        if (menu != null) {
            AuthMenu authMenu = new AuthMenu();
            authMenu.setId(StringUtils.defaultString(menu.getId()));
            authMenu.setText(menu.getName());
            authMenu.setIcon(menu.getIcon());
            authMenu.setUrl(menu.getHref());
            authMenu.setTargetType(menu.getTarget());
            authMenu.setIsOpen("true");
            List<Menu> childList = getChildren(menuList, menu.getId());
            if (childList.size() > 0) {
                for(Menu child : childList) {
                    menuList(authMenu.getChildren(), menuList, child);
                }
            }
            authMenuList.add(authMenu);

        }
    }

    private List<Menu> getChildren(List<Menu> menuList, Long parentId) {

        List<Menu> childMenuList = Lists.newArrayList();
        for(Menu menu : menuList) {
            if (menu.getParentId().compareTo(parentId) == 0 && StringUtils.equals(menu.getIsShow(), "0")) {
                childMenuList.add(menu);
            }
        }

        return childMenuList;

    }

    public static void sortList(List<Menu> list, List<Menu> sourcelist, Long parentId, boolean cascade){
        for (int i=0; i<sourcelist.size(); i++){
            Menu e = sourcelist.get(i);
            if (e.getParentId() != null
                    && e.getParentId() == parentId){
                list.add(e);
                if (cascade){
                    // 判断是否还有子节点, 有则继续获取子节点
                    for (int j=0; j<sourcelist.size(); j++){
                        Menu child = sourcelist.get(j);
                        if (child.getParentId() != null
                                && child.getParentId().equals(e.getId())){
                            sortList(list, sourcelist, e.getId(), true);
                            break;
                        }
                    }
                }
            }
        }
    }
}
