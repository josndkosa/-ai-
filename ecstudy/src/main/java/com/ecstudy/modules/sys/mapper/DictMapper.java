package com.ecstudy.modules.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecstudy.modules.sys.entity.Dict;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 字典管理表DAO接口
 */
@Mapper
public interface DictMapper extends BaseMapper<Dict> {


    List<Dict> findList(Dict dict);
}
