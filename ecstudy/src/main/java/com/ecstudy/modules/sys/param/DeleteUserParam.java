package com.ecstudy.modules.sys.param;

import lombok.Data;

import java.util.List;

/**
* 城市列表Entity
*/
@Data
public class DeleteUserParam {
	
	/**
	 * 需要删除的用户ID
	 */
	private List<Long> list;
	
}