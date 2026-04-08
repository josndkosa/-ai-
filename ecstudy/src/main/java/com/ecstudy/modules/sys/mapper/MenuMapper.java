package com.ecstudy.modules.sys.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecstudy.modules.sys.entity.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单表DAO接口
 */
@Mapper
public interface MenuMapper extends BaseMapper<Menu> {


    Menu getMenu(Long id);

    /**
     * 根据用户ID查询菜单
     *
     * @param userId
     * @param delFlag
     * @return
     */
    List<Menu> findByUserId(@Param("userId") Long userId, @Param("delFlag") Integer delFlag);

    /**
     * 查询所有数据列表
     *
     * @param entity
     * @return
     */
    List<Menu> findAllList(Menu entity);

    List<Menu> getChildren(Menu menu);

    List<Menu> getChildrenList(Menu menu);
}
