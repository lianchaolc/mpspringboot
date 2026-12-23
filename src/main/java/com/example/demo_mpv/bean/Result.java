package com.example.demo_mpv.bean;

import java.io.Serializable;

/**
 * 统一返回类 Result<T>。这是从“写着玩”到“规范工程”最关键的一步，也是面试必问的基础。
 *
 * @param <T> 数据类型
 */

public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码：200 成功，其他失败
     */
    private int code;

    /**
     * 提示信息
     */
    private String msg;

    /**
     * 返回数据
     */
    private T data;

    public Result() {
    }

    public Result(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // ================= 静态工具方法 =================

    /**
     * 成功，无数据
     */
    public static <T> Result<T> ok() {
        return new Result<>(200, "成功", null);
    }

    /**
     * 成功，带数据
     */
    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "成功", data);
    }

    /**
     * 成功，自定义消息 + 数据
     */
    public static <T> Result<T> ok(String msg, T data) {
        return new Result<>(200, msg, data);
    }

    /**
     * 失败，指定 code 和 msg
     */
    public static <T> Result<T> fail(int code, String msg) {
        return new Result<>(code, msg, null);
    }

    /**
     * 失败，默认 500
     */
    public static <T> Result<T> fail(String msg) {
        return new Result<>(500, msg, null);
    }

    // ================= getter / setter =================
    // 如果你用了 Lombok，可以在类上加 @Data，删掉下面这些

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "Result{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                ", data=" + data +
                '}';
    }
}

