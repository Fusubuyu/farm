package com.senior.constant;

/**
 * 返回状态码
 *
 * 
 */
public class HttpStatus {
    /**
     * 操作成功
     */
    public static final int SUCCESS = 200;
    public static final String SUCCESS_MESSAGE = "成功";

    /**
     * 系统内部错误
     */
    public static final int ERROR = 500;
    public static final String ERROR_MESSAGE = "失败";

    /**
     * 参数错误
     */
    public static final int ILLEGAL_ARGUMENT = 400;

    /**
     * 未授权
     */
    public static final int UNAUTHORIZED = 401;

    /**
     * 访问受限，授权过期
     */
    public static final int FORBIDDEN = 403;

}
