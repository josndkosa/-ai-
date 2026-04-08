package com.ecstudy.common.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecstudy.common.constants.DelFlag;
import com.ecstudy.modules.sys.entity.Dict;
import com.ecstudy.modules.sys.mapper.DictMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;

import java.beans.IntrospectionException;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import com.ecstudy.common.redis.RedisUtil;

/**
 * 字典工具类
 * @author admin
 */
public class DictUtils {

	private final static DictMapper dictMapper = SpringContextHolder.getBean(DictMapper.class);
	private final static RedisUtil redisUtil = SpringContextHolder.getBean(RedisUtil.class);

	public static final String CACHE_DICT_MAP = "dictMap";
	
	public static String getDictLabel(String value, String type, String defaultValue){
		if (StringUtils.isNotBlank(type) && StringUtils.isNotBlank(value)){
			for (Dict dict : getDictList(type)){
				if (type.equals(dict.getType()) && value.equals(dict.getValue())){
					return dict.getLabel();
				}
			}
		}
		return defaultValue;
	}
	
	public static String getDictLabels(String values, String type, String defaultValue){
		if (StringUtils.isNotBlank(type) && StringUtils.isNotBlank(values)){
			List<String> valueList = Lists.newArrayList();
			for (String value : StringUtils.split(values, ",")){
				valueList.add(getDictLabel(value, type, defaultValue));
			}
			return StringUtils.join(valueList, ",");
		}
		return defaultValue;
	}

	public static String getDictValue(String label, String type, String defaultLabel){
		if (StringUtils.isNotBlank(type) && StringUtils.isNotBlank(label)){
			for (Dict dict : getDictList(type)){
				if (type.equals(dict.getType()) && label.equals(dict.getLabel())){
					return dict.getValue();
				}
			}
		}
		return defaultLabel;
	}
	
	public static List<Dict> getDictList(String type){
		@SuppressWarnings("unchecked")
		Map<String, List<Dict>> dictMap = (Map<String, List<Dict>>)redisUtil.get(CACHE_DICT_MAP);
		if (dictMap==null){
			dictMap = Maps.newHashMap();

			LambdaQueryWrapper<Dict> lqw = new LambdaQueryWrapper<>();
			lqw.eq(Dict::getDelFlag, DelFlag.NORMAL);
			lqw.orderByAsc(Dict::getSort);
			List<Dict> list = dictMapper.selectList(lqw);

			for (Dict dict : list){
				List<Dict> dictList = dictMap.get(dict.getType());
				if (dictList != null){
					dictList.add(dict);
				}else{
					dictMap.put(dict.getType(), Lists.newArrayList(dict));
				}
			}
			redisUtil.set(CACHE_DICT_MAP, dictMap);
		}
		List<Dict> dictList = dictMap.get(type);
		if (dictList == null){
			dictList = Lists.newArrayList();
		}
		return dictList;
	}

	// 反射根据对象和属性名获取属性值
	public static Object getValue(Object obj, String filed) {
		try {
			Class clazz = obj.getClass();
			PropertyDescriptor pd = new PropertyDescriptor(filed, clazz);
			Method getMethod = pd.getReadMethod();//获得get方法

			if (pd != null) {

				Object o = getMethod.invoke(obj);//执行get方法返回一个Object
				return o;

			}
		} catch (SecurityException e) {
			e.printStackTrace();
		} catch (IllegalArgumentException e) {
			e.printStackTrace();
		} catch (IntrospectionException e) {
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			e.printStackTrace();
		} catch (InvocationTargetException e) {
			e.printStackTrace();
		}
		
		return null;
	}

	public static void refreshDictList(){
		Map<String, List<Dict>> dictMap = Maps.newHashMap();

		LambdaQueryWrapper<Dict> lqw = new LambdaQueryWrapper<>();
		lqw.eq(Dict::getDelFlag, DelFlag.NORMAL);
		lqw.orderByAsc(Dict::getSort);
		List<Dict> list = dictMapper.selectList(lqw);

		for (Dict dict : list){
			List<Dict> dictList = dictMap.get(dict.getType());
			if (dictList != null){
				dictList.add(dict);
			}else{
				dictMap.put(dict.getType(), Lists.newArrayList(dict));
			}
		}
		redisUtil.set(CACHE_DICT_MAP, dictMap);
	}
}
