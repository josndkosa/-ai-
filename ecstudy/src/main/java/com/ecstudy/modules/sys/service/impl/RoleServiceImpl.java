package com.ecstudy.modules.sys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecstudy.common.service.Page;
import com.ecstudy.common.util.IdWorker;
import com.ecstudy.common.util.StringUtils;
import com.ecstudy.modules.sys.entity.Dict;
import com.ecstudy.modules.sys.entity.Role;
import com.ecstudy.modules.sys.entity.RoleMenu;
import com.ecstudy.modules.sys.mapper.RoleMapper;
import com.ecstudy.modules.sys.mapper.RoleMenuMapper;
import com.ecstudy.modules.sys.service.RoleService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 角色表Service
 */
@Service
@Transactional(readOnly = true)
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    private final RoleMenuMapper roleMenuMapper;

    @Autowired
    public RoleServiceImpl(RoleMenuMapper roleMenuMapper){
        this.roleMenuMapper = roleMenuMapper;
    }
    
    /**
     * 重写save方法，处理主键重复问题
     */
    @Override
    @Transactional(readOnly = false)
    public boolean save(Role role) {
        // 如果ID已存在，则执行更新操作
        if (role.getId() != null) {
            role.setUpdateDate(new Date());
            return updateById(role);
        } else {
            // 如果是新增，则生成ID
            role.setId(IdWorker.getId());
            role.setCreateDate(new Date());
            role.setUpdateDate(new Date());
            return super.save(role);
        }
    }

    @Transactional(readOnly = false)
    public void saveRoleAuth(Role role) {

        // 更新角色与菜单关联
        baseMapper.deleteRoleMenu(role);

        String menuIds = (String)role.get("menuIds");
        String[] menuidArr = StringUtils.split(menuIds, ",");
        if (menuidArr != null && menuidArr.length > 0){
            RoleMenu roleMenu = null;
            for(String menuId : menuidArr) {
                roleMenu = new RoleMenu();
                roleMenu.setRoleId(role.getId());
                roleMenu.setMenuId(NumberUtils.toLong(menuId));
                roleMenuMapper.insert(roleMenu);
            }
        }
    }

    /**
     * 根据entity查询数据列表
     * @param page 分页信息
     * @param entity 查询条件
     * @return
     */
    public Page<Role> findPage(Page<Role> page, Role entity) {

        PageHelper.startPage(page.getPageNo(), page.getPageSize());

        //用PageInfo对结果进行包装
        PageInfo<Role> pageInfo = new PageInfo<>(baseMapper.findList(entity));

        page.setCount(pageInfo.getTotal());
        page.setList(pageInfo.getList());
        return page;
    }
}
