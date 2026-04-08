package com.ecstudy.modules.sys.service;



import com.baomidou.mybatisplus.extension.service.IService;
import com.ecstudy.modules.sys.entity.Menu;

import java.util.List;

/**
 * 菜单表Service
 */
public interface MenuService extends IService<Menu> {


    /**
     * 根据ID查询菜单信息（包含父菜单名称）
     *
     * @param id
     * @return
     */
    Menu getMenu(Long id);

    /**
     * 查询所有数据列表
     *
     * @return
     */
    List<Menu> findAllMenu();

    List<Menu> findMenuByUserId(Long userId);

    /**
     * 获取二级菜单(功能菜单)
     *
     * @param id
     * @return
     */
    List<Menu> getChildren(Long id);

    /**
     * 获取二级菜单(功能菜单)
     *
     * @param menu
     * @return
     */
    List<Menu> getChildrenList(Menu menu);

}
