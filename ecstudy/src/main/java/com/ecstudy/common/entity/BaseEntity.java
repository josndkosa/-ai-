package com.ecstudy.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Entity支持类
 *
 * Created by admin
 */
public class BaseEntity<T> implements Serializable {

    /**
	 * 
	 */
	private static final long serialVersionUID = -8824582564066048643L;

    @TableField(exist = false) // 表示该字段不在数据库中
    private Map<String, Object> extraInfo = new HashMap<>();


    public BaseEntity() {
    }

    public Map<String, Object> set(String key, Object value, boolean force) {
        if (force || value != null) {
            extraInfo.put(key, value);
        }
        return extraInfo;
    }

    public Map<String, Object> set(String key, Object value) {
        return this.set(key, value, true);
    }

    public Object get(String key) {
        return extraInfo.get(key);
    }
}
