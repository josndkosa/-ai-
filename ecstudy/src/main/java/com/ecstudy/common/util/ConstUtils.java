package com.ecstudy.common.util;

import com.ecstudy.common.annotation.ConstName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;

/**
 * 常量信息获取工具
 * 
 * @author Chen Mohan
 */
public class ConstUtils {

	/**
	 * 日志对象
	 */
	protected static Logger logger = LoggerFactory.getLogger(ConstUtils.class);
	private static  String path = "com.dmsoft.common.constants.";

	/**
	 * 验证传入的值是否在常量对象里
	 */
	public static boolean hasExist(Class<?> cls, Long value) {
		boolean ret = false;
		if (value != null) {
			try {
				Field[] fields = cls.getFields();
				for (Field field : fields) {
					if (value == field.getLong(cls)) {
						ret = true;
						break;
					}
				}
			} catch (Throwable t) {
				t.printStackTrace();
			}
		}
		return ret;
	}

	/**
	 * 根据常量对象和值获取常量名称
	 *
	 * @param cls
	 *            常量对象
	 * @param value
	 *            值
	 * @return 常量显示名称
	 */
	public static String getName(Class<?> cls, Integer value) {
		String ret = "";
		if (value != null) {
			try {
				Field[] fields = cls.getFields();
				for (Field field : fields) {
					ConstName constName = field.getAnnotation(ConstName.class);
					if (field.getInt(cls) == value) {
						ret = constName.cnName();
						break;
					}
				}
			} catch (Throwable t) {
				t.printStackTrace();
			}
		}
		return ret;
	}

	/**
	 * 根据常量对象 和 标签名称 获取值
	 * @param cls 常量对象
	 * @param name 标签名称
     * @return
     */
	public static Integer getVal(Class<?> cls, String name) {
		Integer ret = null;
		if (!StringUtils.isBlank(name)) {
			try {
				Field[] fields = cls.getFields();
				for (Field field : fields) {
					ConstName constName = field.getAnnotation(ConstName.class);
					if (name.equals(constName.cnName())){
						ret = field.getInt(cls);
						break;
					}
				}
			}catch (Throwable t) {
				t.printStackTrace();
			}
		}
		return ret;
	}

	/**
	 * 验证传入的值是否在常量对象里
	 *
	 * @param clsName 常量名称
	 * @param value   值
	 * @return 是否包含 默认否
	 */
	public static boolean hasExist(String clsName, Long value) {
		Class<?> clazz;
		try {
			clazz = Class.forName(path + clsName);
			return hasExist(clazz, value);
		} catch (Throwable e) {
			e.printStackTrace();
			logger.error(e.getMessage(), e);
			return false;
		}
	}

	/**
	 * 根据常量对象和值获取常量名称
	 *
	 * @param clsName 常量对象
	 * @param value   值
	 * @return 常量显示名称
	 */
	public static String getName(String clsName, Integer value) {
		Class<?> clazz;
		try {
			clazz = Class.forName(path + clsName);
			return getName(clazz, value);
		} catch (Throwable e) {
			e.printStackTrace();
			logger.error(e.getMessage(), e);
			return "未知";
		}
	}
}
