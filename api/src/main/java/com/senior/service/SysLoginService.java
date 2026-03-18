package com.senior.service;

import java.util.Date;

import javax.annotation.Resource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.senior.common.base.LoginUser;
import com.senior.common.kits.IpUtils;
import com.senior.common.kits.ServletUtils;
import com.senior.constant.Constants;
import com.senior.domain.model.SysLoginInfo;
import com.senior.domain.model.SysUser;
import com.senior.exception.BusinessRuntimeException;
import com.senior.security.TokenService;

/**
 * 登录校验方法
 */
@Component
public class SysLoginService {

    @Value("${admin.openCaptcha}")
    private Boolean openCaptcha;

    @Resource
    private TokenService tokenService;
    @Resource
    private AuthenticationManager authenticationManager;
    @Resource
    private RedisCache redisCache;
    @Resource
    private SysUserService userService;
    @Resource
    private SysLoginInfoService sysLoginInfoService;

    /**
     * 登录验证
     *
     * @param username 用户名
     * @param password 密码
     * @param code 验证码
     * @param uuid 唯一标识
     * @return 结果
     */
    public String login(String username, String password, String code, String uuid) {
        boolean captchaOnOff = openCaptcha;
        // 验证码开关
        if (captchaOnOff) {
            validateCaptcha(username, code, uuid);
        }
        // 用户验证
        Authentication authentication;
        try {
            // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
            authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } catch (Exception e) {
            if (e instanceof BadCredentialsException) {
                SysLoginInfo loginInfo = sysLoginInfoService.buildLoginInfo(username, Constants.LOGIN_FAIL,
                        "用户不存在/密码错误");
                sysLoginInfoService.insertLogininfor(loginInfo);
                throw new BusinessRuntimeException();
            } else {
                SysLoginInfo loginInfo = sysLoginInfoService.buildLoginInfo(username, Constants.LOGIN_FAIL,
                        e.getMessage());
                sysLoginInfoService.insertLogininfor(loginInfo);
                throw new BusinessRuntimeException(e.getMessage());
            }
        }
        SysLoginInfo loginInfo = sysLoginInfoService.buildLoginInfo(username, Constants.LOGIN_SUCCESS,
                "登录成功");
        sysLoginInfoService.insertLogininfor(loginInfo);
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        recordLoginInfo(loginUser.getUserId());
        // 生成token
        return tokenService.createToken(loginUser);
    }

    /**
     * 校验验证码
     *
     * @param username 用户名
     * @param code 验证码
     * @param uuid 唯一标识
     * @return 结果
     */
    public void validateCaptcha(String username, String code, String uuid) {
        String verifyKey = Constants.CAPTCHA_CODE_KEY + uuid;
        String captcha = redisCache.getCacheObject(verifyKey);
        redisCache.deleteObject(verifyKey);
        if (captcha == null) {
            SysLoginInfo loginInfo = sysLoginInfoService.buildLoginInfo(username, Constants.LOGIN_FAIL,
                    "验证码已失效");
            sysLoginInfoService.insertLogininfor(loginInfo);
            throw new BusinessRuntimeException();
        }
        if (!code.equalsIgnoreCase(captcha)) {
            SysLoginInfo loginInfo = sysLoginInfoService.buildLoginInfo(username, Constants.LOGIN_FAIL,
                    "验证码错误");
            sysLoginInfoService.insertLogininfor(loginInfo);
            throw new BusinessRuntimeException();
        }
    }

    /**
     * 记录登录信息
     *
     * @param userId 用户ID
     */
    public void recordLoginInfo(Long userId) {
        SysUser sysUser = new SysUser();
        sysUser.setUserId(userId);
        sysUser.setLoginIp(IpUtils.getIpAddress(ServletUtils.getRequest()));
        sysUser.setLoginDate(new Date());
        userService.updateUserProfile(sysUser);
    }
}
