package com.ecstudy.common.result;

/**
 * Created by admin
 */
public class Result {

    private int code;
    private String message;
    private Object data;



    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public Object getData() {
        return data;
    }

    public Result() {

    }

    public Result(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public Result(int code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public Result setMsg(int code, String message) {
        this.code = code;
        this.message = message;
        this.data = "no content";
        return this;
    }
    
    public Result setMsg(ResultCode resultCode) {
        this.code = resultCode.getCode();
        this.message = resultCode.getMsg();
        this.data = "no content";
        return this;
    }

    public Result setMsg(int code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
        return this;
    }

}
