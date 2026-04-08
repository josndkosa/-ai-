package com.ecstudy.modules.sys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecstudy.common.constants.DelFlag;
import com.ecstudy.modules.sys.mapper.MenuMapper;
import com.ecstudy.modules.sys.service.MenuService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ecstudy.modules.sys.entity.Menu;

import java.util.List;

/**
 * 菜单表Service
 */
@Service
@Transactional(readOnly = true)
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {


    /**
     * 根据ID查询菜单信息（包含父菜单名称）
     *
     * @param id
     * @return
     */
    public Menu getMenu(Long id) {
        return baseMapper.getMenu(id);
    }

    /**
     * 查询所有数据列表
     *
     * @return
     */
    public List<Menu> findAllMenu() {
        List<Menu> menuList = null;
        Menu record = new Menu();
        record.setDelFlag(DelFlag.NORMAL);
        menuList = baseMapper.findAllList(record);

        return menuList;
    }

    public List<Menu> findMenuByUserId(Long userId) {
        return baseMapper.findByUserId(userId, DelFlag.NORMAL);
    }

    /**
     * 获取二级菜单(功能菜单)
     *
     * @param id
     * @return
     */
    public List<Menu> getChildren(Long id) {
        Menu menu = new Menu();
        menu.setId(id);
        return baseMapper.getChildren(menu);
    }

    /**
     * 获取二级菜单(功能菜单)
     *
     * @param menu
     * @return
     */
    public List<Menu> getChildrenList(Menu menu) {
        return baseMapper.getChildrenList(menu);
    }

}
