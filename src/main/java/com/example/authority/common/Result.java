package com.example.authority.common;

import lombok.Data;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * @program: authority-2026.0.1
 * @ClassName: Constant
 * @description: 统一封装返回体
 * @author:dyy
 * @Version 3.0
 **/
@Data
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    // 状态码
    private int code;
    // 提示信息message
    private String msg;
    // 返回的数据类型
    private T data;

    /**
     * 直接返回成功结果
     * @param data
     * @return
     */
    public static <T> Result<T> success(T data) {
        return success(200, "操作成功", data);
    }

    /**
     * 自定义返回成功结果
     * @param code
     * @param msg
     * @param data
     * @return
     */
    public static <T> Result<T> success(int code, String msg, T data) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMsg(msg);
        r.setData(data);
        return r;
    }


    /**
     * 不带结果直接返回成功
     * @return
     */
    public static Result<Void> success() {
        Result<Void> r = new Result<>();
        r.setCode(200);
        r.setMsg("操作成功");
        return r;
    }

    /**
     * 直接返回失败信息
     * @return
     */
    public static Result<Void> error() {
        return error(400, "操作失败", null);
    }

    /**
     * 带参数返回失败信息
     * @param msg
     * @return
     */
    public static Result<Void> error(String msg) {
        return error(400, msg, null);
    }

    /**
     * 自定义返回失败信息
     * @param code
     * @param msg
     * @param data
     * @return
     */
    public static <T> Result<T> error(int code, String msg, T data) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMsg(msg);
        r.setData(data);
        return r;
    }

    /**
     * 支持链式调用的 data 方法
     */
    public Result<T> data(String key, Object value) {
        if (this.data == null) {
            this.data = (T) new HashMap<>();
        }
        if (this.data instanceof Map) {
            ((Map<String, Object>) this.data).put(key, value);
        }
        return this;
    }
}
