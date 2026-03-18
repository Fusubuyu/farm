package com.senior.domain.model;

import java.util.Date;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.senior.common.base.BaseEntity;

import lombok.Data;

/**
 * 操作日志记录表 oper_log
 */
@Data
public class SysOpLog extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 日志主键 */
    @ExcelProperty(value = "操作日志ID")
    private Long operId;

    /** 操作模块 */
    @ExcelProperty(value = "操作模块")
    private String title;

    /** 业务类型（0其它 1新增 2修改 3删除） */
    @ExcelIgnore
    private Integer businessType;

    @ExcelProperty(value = "操作类型")
    private String businessTypeDesc;
    /** 业务类型数组 */
    @ExcelIgnore
    private Integer[] businessTypes;
    /** 请求方法 */
    @ExcelProperty(value = "请求方法")
    private String method;
    /** 请求方式 */
    @ExcelProperty(value = "请求方式")
    private String requestMethod;
    /** 操作类别（0其它 1后台用户 2手机端用户） */
    @ExcelIgnore
    private Integer operatorType;
    /** 操作人员 */
    @ExcelProperty(value = "操作人员")
    private String operName;
    /** 部门名称 */
    @ExcelIgnore
    private String deptName;
    /** 请求url */
    @ExcelIgnore
    private String operUrl;
    /** 操作地址 */
    @ExcelIgnore
    private String operIp;
    /** 操作地点 */
    @ExcelIgnore
    private String operLocation;
    /** 请求参数 */
    @ExcelIgnore
    private String operParam;
    /** 返回参数 */
    @ExcelIgnore
    private String jsonResult;
    /** 操作状态（0正常 1异常） */
    @ExcelIgnore
    private Integer status;
    /** 错误消息 */
    @ExcelIgnore
    private String errorMsg;
    /** 操作时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "操作时间")
    private Date operTime;

    public String getBusinessTypeDesc() {
        if (businessType == null) {
            return "";
        }
        if (0 == businessType) {
            return "其它";
        } else if (1 == businessType) {
            return "新增";
        } else if (2 == businessType) {
            return "修改";
        } else if (3 == businessType) {
            return "删除";
        } else if (4 == businessType) {
            return "授权";
        } else if (5 == businessType) {
            return "导出";
        } else if (6 == businessType) {
            return "导入";
        } else if (7 == businessType) {
            return "强退";
        } else if (8 == businessType) {
            return "生成代码";
        } else if (9 == businessType) {
            return "清空数据";
        } else {
            return "";
        }
    }
}
