package com.senior.service;

import java.util.List;

import com.senior.domain.model.SysLoginInfo;

/**
 * 系统访问日志情况信息 服务层
 *
 *
 */
public interface SysLoginInfoService {
    /**
     * 新增系统登录日志
     *
     * @param logininfor 访问日志对象
     */
    void insertLogininfor(SysLoginInfo logininfor);

    SysLoginInfo buildLoginInfo(String username, String status, String message);

    /**
     * 查询系统登录日志集合
     *
     * @param logininfor 访问日志对象
     * @return 登录记录集合
     */
    List<SysLoginInfo> selectLogininforList(SysLoginInfo logininfor);

    Long selectLogininforCount(SysLoginInfo logininfor);

    /**
     * 批量删除系统登录日志
     *
     * @param infoIds 需要删除的登录日志ID
     * @return
     */
    int deleteLogininforByIds(Long[] infoIds);

    /**
     * 清空系统登录日志
     */
    void cleanLogininfor();
}
