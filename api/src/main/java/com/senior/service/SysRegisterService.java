package com.senior.service;

import javax.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.senior.common.base.RegisterBody;
import com.senior.common.kits.SecurityUtils;
import com.senior.constant.Constants;
import com.senior.constant.UserConstants;
import com.senior.domain.model.SysLoginInfo;
import com.senior.domain.model.SysUser;
import com.senior.exception.BusinessRuntimeException;

;

/**
 * 注册校验方法
 *
 *
 */
@Component
public class SysRegisterService {
    @Value("${admin.openCaptcha}")
    private Boolean openCaptcha;

    @Resource
    private SysUserService userService;
    @Resource
    private RedisCache redisCache;
    @Resource
    private SysLoginInfoService sysLoginInfoService;

    /**
     * 注册
     */
    public String register(RegisterBody registerBody) {
        String msg = "", username = registerBody.getUsername(), password = registerBody.getPassword();

        boolean captchaOnOff = openCaptcha;
        // 验证码开关
        if (captchaOnOff) {
            validateCaptcha(username, registerBody.getCode(), registerBody.getUuid());
        }

        if (StringUtils.isEmpty(username)) {
            msg = "用户名不能为空";
        } else if (StringUtils.isBlank(password)) {
            msg = "用户密码不能为空";
        } else if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH) {
            msg = "账户长度必须在2到20个字符之间";
        } else if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH) {
            msg = "密码长度必须在5到20个字符之间";
        } else if (UserConstants.NOT_UNIQUE.equals(userService.checkUserNameUnique(username))) {
            msg = "保存用户'" + username + "'失败，注册账号已存在";
        } else {
            SysUser sysUser = new SysUser();
            sysUser.setUserName(username);
            sysUser.setNickName(username);
            sysUser.setPassword(SecurityUtils.encryptPassword(registerBody.getPassword()));
            boolean regFlag = userService.registerUser(sysUser);
            if (!regFlag) {
                msg = "注册失败,请联系系统管理人员";
            } else {
                SysLoginInfo loginInfo = sysLoginInfoService.buildLoginInfo(username, Constants.REGISTER,
                        "注册成功");
                sysLoginInfoService.insertLogininfor(loginInfo);
            }
        }
        return msg;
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
            throw new BusinessRuntimeException();
        }
        if (!code.equalsIgnoreCase(captcha)) {
            throw new BusinessRuntimeException();
        }
    }
}
