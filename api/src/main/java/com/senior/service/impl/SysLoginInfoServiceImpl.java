package com.senior.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.senior.common.kits.IpUtils;
import com.senior.common.kits.ServletUtils;
import com.senior.constant.Constants;
import com.senior.dao.SysLoginInfoDao;
import com.senior.domain.model.SysLoginInfo;
import com.senior.service.SysLoginInfoService;

import eu.bitwalker.useragentutils.UserAgent;

;

/**
 * 系统访问日志情况信息 服务层处理
 */
@Service
public class SysLoginInfoServiceImpl implements SysLoginInfoService {

    @Resource
    private SysLoginInfoDao logininforMapper;

    /**
     * 新增系统登录日志
     *
     * @param logininfor 访问日志对象
     */
    @Override
    public void insertLogininfor(SysLoginInfo logininfor) {
        logininforMapper.insertLoginInfo(logininfor);
    }

    @Override
    public SysLoginInfo buildLoginInfo(String username, String status, String message) {
        final UserAgent userAgent = UserAgent.parseUserAgentString(ServletUtils.getRequest().getHeader("User-Agent"));
        final String ip = IpUtils.getIpAddress(ServletUtils.getRequest());
        String address = "内网IP";
        // 获取客户端操作系统
        String os = userAgent.getOperatingSystem().getName();
        // 获取客户端浏览器
        String browser = userAgent.getBrowser().getName();
        // 封装对象
        SysLoginInfo logininfor = new SysLoginInfo();
        logininfor.setUserName(username);
        logininfor.setIpaddr(ip);
        logininfor.setLoginLocation(address);
        logininfor.setBrowser(browser);
        logininfor.setOs(os);
        logininfor.setMsg(message);
        // 日志状态
        if (StringUtils.equalsAny(status, Constants.LOGIN_SUCCESS, Constants.LOGOUT, Constants.REGISTER)) {
            logininfor.setStatus(Constants.SUCCESS);
        } else if (Constants.LOGIN_FAIL.equals(status)) {
            logininfor.setStatus(Constants.FAIL);
        }
        return logininfor;
    }

    /**
     * 查询系统登录日志集合
     *
     * @param logininfor 访问日志对象
     * @return 登录记录集合
     */
    @Override
    public List<SysLoginInfo> selectLogininforList(SysLoginInfo logininfor) {
        return logininforMapper.selectLoginInfoList(logininfor);
    }

    @Override
    public Long selectLogininforCount(SysLoginInfo logininfor) {
        return logininforMapper.selectLogininforCount(logininfor);
    }

    /**
     * 批量删除系统登录日志
     *
     * @param infoIds 需要删除的登录日志ID
     * @return
     */
    @Override
    public int deleteLogininforByIds(Long[] infoIds) {
        return logininforMapper.deleteLoginInfoByIds(infoIds);
    }

    /**
     * 清空系统登录日志
     */
    @Override
    public void cleanLogininfor() {
        logininforMapper.cleanLoginInfo();
    }
}
