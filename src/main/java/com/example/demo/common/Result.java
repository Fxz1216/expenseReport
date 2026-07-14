package com.example.demo.common;

import lombok.Data;

@Data
public class Result<T> {
    /** 状态码：200成功，400参数错误，409乐观锁冲突，500服务器错误 */
    private Integer code;
    /** 提示信息 */
    private String message;
    /** 数据 */
    private T data;
    private Result() {
    }
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("成功");
        result.setData(data);
        return result;
    }
    /**
     * 成功
     * 无数据
     * Result.success()
     */
    public static <T> Result<T> success() {
        return success(null);
    }
    /**
     * 失败
     * Result.error(400,参数错误)
     */
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
    /**
     * 成功（自定义消息）
     * Result.success("提交成功", null)
     */
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }
}
