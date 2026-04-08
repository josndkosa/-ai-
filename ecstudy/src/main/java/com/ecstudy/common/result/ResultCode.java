package com.ecstudy.common.result;

import com.ecstudy.common.util.StringUtils;

/**
 * Created by admin
 */
public enum ResultCode {

    // 基础CODE
    SUCCESS(0, "成功"),
    FAIL(1, "请求失败，请稍后再试"),
    PHONE_FAIL(127, "请输入正确的手机号"),
	OLD_PWD_ERROR(142, "旧密码错误，请重新输入"),
    OLD_PWD_EMPTY(143, "旧密码与新密码均不能为空");
	

    private int code;
    private String msg;

    ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public ResultCode setMsg(String msg) {
        this.msg = msg;
        return this;
    }
    
 // 普通方法
    public static Result getName(String key) {
    	
    	Result resCode = new Result();
    	for (ResultCode e : ResultCode.values()) {
    		if (StringUtils.equals(key, e.toString())) {
    			resCode.setMsg(e.getCode(), e.getMsg());
    		}
        }
    	return resCode;
    }
}
