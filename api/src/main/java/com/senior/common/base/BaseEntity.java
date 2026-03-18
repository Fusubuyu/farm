package com.senior.common.base;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Entity基类
 */
@Data
@SuperBuilder
@NoArgsConstructor
public class BaseEntity implements Serializable, PageQuery {
    private static final long serialVersionUID = 1L;

    /** 搜索值 */
    @ExcelIgnore
    private String searchValue;

    /** 创建者 */
    @ExcelProperty(value = "创建者")
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /** 更新者 */
    @ExcelIgnore
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelIgnore
    private Date updateTime;

    /** 备注 */
    @ExcelIgnore
    private String remark;

    /** 请求参数 */
    @ExcelIgnore
    private Map<String, Object> params;

    /**
     * 每页条数
     */
    @ExcelIgnore
    private Integer pageSize;

    /**
     * 当前页码
     */
    @ExcelIgnore
    private Integer pageNum;

    public Map<String, Object> getParams() {
        if (params == null) {
            params = new HashMap<>();
        }
        return params;
    }
}
