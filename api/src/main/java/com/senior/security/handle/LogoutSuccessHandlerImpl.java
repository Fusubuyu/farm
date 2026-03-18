package com.senior.security.handle;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import com.alibaba.fastjson.JSON;
import com.senior.common.base.HttpResult;
import com.senior.common.base.LoginUser;
import com.senior.common.kits.ServletUtils;
import com.senior.constant.Constants;
import com.senior.constant.HttpStatus;
import com.senior.domain.model.SysLoginInfo;
import com.senior.security.TokenService;
import com.senior.service.SysLoginInfoService;

/**
 * 自定义退出处理类 返回成功
 *
 *
 */
@Configuration
public class LogoutSuccessHandlerImpl implements LogoutSuccessHandler {
    @Resource
    private TokenService tokenService;
    @Resource
    private SysLoginInfoService sysLoginInfoService;

    /**
     * 退出处理
     *
     * @return
     */
    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) {
        LoginUser loginUser = tokenService.getLoginUser(request);
        if (loginUser != null) {
            String userName = loginUser.getUsername();
            // 删除用户缓存记录
            tokenService.delLoginUser(loginUser.getToken());
            // 记录用户退出日志
            SysLoginInfo loginInfo = sysLoginInfoService.buildLoginInfo(userName, Constants.LOGOUT, "退出成功");
            sysLoginInfoService.insertLogininfor(loginInfo);
        }
        ServletUtils.renderString(response, JSON.toJSONString(HttpResult.error(HttpStatus.SUCCESS, "退出成功")));
    }

}
