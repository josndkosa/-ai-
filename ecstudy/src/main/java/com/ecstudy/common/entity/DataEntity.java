package com.ecstudy.common.entity;

import lombok.Data;

import java.io.Serial;
import java.util.Date;

/**
 * 数据Entity类
 */
@Data
public class DataEntity<T> extends BaseEntity<T> {

	@Serial
	private static final long serialVersionUID = 1L;

	/**
	 * 创建者
	 */
	protected Long id;

	/**
	 * 创建者
	 */
	protected String createBy;
	/**
	 * 创建日期
	 */
	protected Date createDate;
	/**
	 * 更新者
	 */
	protected String updateBy;
	/**
	 * 更新日期
	 */
	protected Date updateDate;
	
	/**
	 * 备注信息
	 */
	protected String remarks;
	
	/**
	 * 删除标识符
	 */
	protected Integer delFlag;

	public DataEntity() {
		delFlag = 0;
	}

}
