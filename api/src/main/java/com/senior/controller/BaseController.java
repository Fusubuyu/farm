package com.senior.controller;

import java.beans.PropertyEditorSupport;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;

import com.senior.common.base.HttpResult;
import com.senior.common.base.LoginUser;
import com.senior.common.base.TableDataInfo;
import com.senior.common.kits.DateTimeKits;
import com.senior.common.kits.SecurityUtils;
import com.senior.constant.HttpStatus;

/**
 * web层通用数据处理
 *
 *
 */
public class BaseController {
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 将前台传递过来的日期格式的字符串，自动转化为Date类型
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        // Date 类型转换
        binder.registerCustomEditor(Date.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                setValue(DateTimeKits.parseDate(text));
            }
        });
    }

    /**
     * 导出Excel时设置response的header等必要信息
     *
     * @param servletResponse
     * @param fileName
     */
    protected void setExcelResponse(HttpServletResponse servletResponse, String fileName) {
        servletResponse.setContentType("application/vnd.ms-excel");
        servletResponse.setCharacterEncoding("utf-8");
        servletResponse.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
    }

    /**
     * 响应请求分页数据
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    protected TableDataInfo getDataTable(List<?> list, long total) {
        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setMsg("查询成功");
        rspData.setRows(list);
        rspData.setTotal(total);
        return rspData;
    }

    /**
     * 返回成功
     */
    public HttpResult success() {
        return HttpResult.success();
    }

    /**
     * 返回失败消息
     */
    public HttpResult error() {
        return HttpResult.error();
    }

    /**
     * 返回成功消息
     */
    public HttpResult success(String message) {
        return HttpResult.success(message);
    }

    /**
     * 返回失败消息
     */
    public HttpResult error(String message) {
        return HttpResult.error(message);
    }

    /**
     * 响应返回结果
     *
     * @param rows 影响行数
     * @return 操作结果
     */
    protected HttpResult toAjax(int rows) {
        return rows > 0 ? HttpResult.success() : HttpResult.error();
    }

    /**
     * 响应返回结果
     *
     * @param result 结果
     * @return 操作结果
     */
    protected HttpResult toAjax(boolean result) {
        return result ? success() : error();
    }

    /**
     * 获取用户缓存信息
     */
    public LoginUser getLoginUser() {
        return SecurityUtils.getLoginUser();
    }

    /**
     * 获取登录用户id
     */
    public Long getUserId() {
        return getLoginUser().getUserId();
    }

    /**
     * 获取登录用户名
     */
    public String getUsername() {
        return getLoginUser().getUsername();
    }
}
