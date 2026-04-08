package com.ecstudy.modules.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecstudy.common.constants.DelFlag;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.result.ResultCode;
import com.ecstudy.common.service.Page;
import com.ecstudy.common.util.StringUtils;
import com.ecstudy.modules.sys.entity.User;
import com.ecstudy.modules.sys.entity.UserRole;
import com.ecstudy.modules.sys.mapper.UserMapper;
import com.ecstudy.modules.sys.mapper.UserRoleMapper;
import com.ecstudy.modules.sys.param.DeleteUserParam;
import com.ecstudy.modules.sys.service.UserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 系统用户表Service
 */
@Service
@Transactional(readOnly = true)
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserRoleMapper userRolemapper;

    @Autowired
    public UserServiceImpl(UserRoleMapper userRolemapper){
        this.userRolemapper = userRolemapper;
    }

    @Override
    public User getUserByLoginName(String loginName) {
        return baseMapper.getUserByLoginName(loginName);
    }

    public Page<User> findPage(Page<User> page, User entity) {

        PageHelper.startPage(page.getPageNo(), page.getPageSize());

        //用PageInfo对结果进行包装
        PageInfo<User> pageInfo = new PageInfo<>(baseMapper.findList(entity));

        page.setCount(pageInfo.getTotal());
        page.setList(pageInfo.getList());
        return page;
    }

    @Transactional(readOnly = false)
    public Result saveUser(User user, Long[] roleIds) {

        if (user.getId() != null) {
            LambdaQueryWrapper<UserRole> lqwUR = new LambdaQueryWrapper<>();
            lqwUR.eq(UserRole::getUserId, user.getId());
            userRolemapper.delete(lqwUR);
        }

        User entity = baseMapper.selectById(user.getId());
        if (entity == null) {
            user.setCreateBy(null);
            user.setCreateDate(new Date());
            user.setUpdateBy(null);
            user.setUpdateDate(new Date());
            user.setDelFlag(DelFlag.NORMAL);
            baseMapper.insert(user);
        } else {
            if(StringUtils.isBlank(user.getPassword())) {
                user.setPassword(entity.getPassword());
                user.setSalt(entity.getSalt());
            }
            user.setUpdateBy(null);
            user.setUpdateDate(new Date());
            user.setDelFlag(DelFlag.NORMAL);
            baseMapper.updateById(user);
        }

        for (Long roleId : roleIds) {
            UserRole role = new UserRole();
            role.setRoleId(roleId);
            role.setUserId(user.getId());
            role.setDelFlag(DelFlag.NORMAL);
            role.setCreateDate(new Date());
            role.setUpdateDate(role.getCreateDate());
            userRolemapper.insert(role);
        }
        return new Result().setMsg(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg(), user);
    }

    /**
     * 删除用户
     */
    @Override
    @Transactional(readOnly = false)
    public void deleteUser(String ids) {
        String[] idArr = ids.split(",");
        List<Long> idList = new ArrayList<Long>();
        for (int i=0; i < idArr.length; i++) {
            idList.add(Long.parseLong(idArr[i]));
        }
        DeleteUserParam param = new DeleteUserParam();
        param.setList(idList);

        // 删除用户
        baseMapper.deleteBatchIds(idList);

        // 删除用户角色
        LambdaQueryWrapper<UserRole> lqwUR = new LambdaQueryWrapper<>();
        lqwUR.in(UserRole::getUserId, idList);
        userRolemapper.delete(lqwUR);
    }
}
