package com.senior.domain.model;

import java.util.Date;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.senior.common.base.BaseEntity;

import lombok.Data;

/**
 * 系统访问记录表 sys_logininfor
 */
@Data
public class SysLoginInfo extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** ID */
    @ExcelProperty(value = "登录日志ID")
    private Long infoId;

    /** 用户账号 */
    @ExcelProperty(value = "用户账号")
    private String userName;

    /** 登录状态 0成功 1失败 */
    @ExcelIgnore
    private String status;

    @ExcelProperty(value = "登录状态")
    private String statusDesc;
    /** 登录IP地址 */
    @ExcelProperty(value = "登录地址")
    private String ipaddr;
    /** 登录地点 */
    @ExcelIgnore
    private String loginLocation;
    /** 浏览器类型 */
    @ExcelProperty(value = "浏览器")
    private String browser;
    /** 操作系统 */
    @ExcelProperty(value = "操作系统")
    private String os;
    /** 提示消息 */
    @ExcelProperty(value = "操作信息")
    private String msg;
    /** 访问时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "登录时间")
    private Date loginTime;

    public String getStatusDesc() {
        if ("0".equals(status)) {
            return "成功";
        } else if ("1".equals(status)) {
            return "失败";
        } else {
            return "";
        }
    }
}
