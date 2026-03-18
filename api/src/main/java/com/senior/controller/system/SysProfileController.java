package com.senior.controller.system;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.senior.annotation.Log;
import com.senior.common.base.HttpResult;
import com.senior.common.base.LoginUser;
import com.senior.common.kits.SecurityUtils;
import com.senior.constant.UserConstants;
import com.senior.controller.BaseController;
import com.senior.domain.model.SysUser;
import com.senior.enums.BusinessType;
import com.senior.security.TokenService;
import com.senior.service.ImageService;
import com.senior.service.SysUserService;

;

/**
 * 个人信息 业务处理
 *
 *
 */
@RestController
@RequestMapping("/system/user/profile")
public class SysProfileController extends BaseController {
    @Resource
    private SysUserService userService;
    @Resource
    private TokenService tokenService;
    @Resource
    private ImageService imageService;

    /**
     * 个人信息
     */
    @GetMapping
    public HttpResult profile() {
        LoginUser loginUser = getLoginUser();
        SysUser user = loginUser.getUser();
        HttpResult ajax = HttpResult.success(user);
        ajax.put("roleGroup", userService.selectUserRoleGroup(loginUser.getUsername()));
        ajax.put("postGroup", userService.selectUserPostGroup(loginUser.getUsername()));
        return ajax;
    }

    /**
     * 修改用户
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public HttpResult updateProfile(@RequestBody SysUser user) {
        if (StringUtils.isNotEmpty(user.getPhonenumber())
                && UserConstants.NOT_UNIQUE.equals(userService.checkPhoneUnique(user))) {
            return HttpResult.error("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
        }
        if (StringUtils.isNotEmpty(user.getEmail())
                && UserConstants.NOT_UNIQUE.equals(userService.checkEmailUnique(user))) {
            return HttpResult.error("修改用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        LoginUser loginUser = getLoginUser();
        SysUser sysUser = loginUser.getUser();
        user.setUserId(sysUser.getUserId());
        user.setPassword(null);
        if (userService.updateUserProfile(user) > 0) {
            // 更新缓存用户信息
            sysUser.setNickName(user.getNickName());
            sysUser.setPhonenumber(user.getPhonenumber());
            sysUser.setEmail(user.getEmail());
            sysUser.setSex(user.getSex());
            tokenService.setLoginUser(loginUser);
            return HttpResult.success();
        }
        return HttpResult.error("修改个人信息异常，请联系管理员");
    }

    /**
     * 重置密码
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping("/updatePwd")
    public HttpResult updatePwd(String oldPassword, String newPassword) {
        LoginUser loginUser = getLoginUser();
        String userName = loginUser.getUsername();
        String password = loginUser.getPassword();
        if (!SecurityUtils.matchesPassword(oldPassword, password)) {
            return HttpResult.error("修改密码失败，旧密码错误");
        }
        if (SecurityUtils.matchesPassword(newPassword, password)) {
            return HttpResult.error("新密码不能与旧密码相同");
        }
        if (userService.resetUserPwd(userName, SecurityUtils.encryptPassword(newPassword)) > 0) {
            // 更新缓存用户密码
            loginUser.getUser().setPassword(SecurityUtils.encryptPassword(newPassword));
            tokenService.setLoginUser(loginUser);
            return HttpResult.success();
        }
        return HttpResult.error("修改密码异常，请联系管理员");
    }

    /**
     * 头像上传
     */
    @Log(title = "用户头像", businessType = BusinessType.UPDATE)
    @PostMapping("/avatar")
    public HttpResult avatar(@RequestParam("avatarfile") MultipartFile file, HttpServletRequest request) {
        if (file.isEmpty()) {
            return HttpResult.error("上传头像不能为空");
        }
        LoginUser loginUser = getLoginUser();
        String base64Avatar = imageService.convertToBase64(file, request);
        if (userService.updateUserAvatar(loginUser.getUsername(), base64Avatar)) {
            HttpResult ajax = HttpResult.success();
            ajax.put("imgUrl", base64Avatar);
            // 更新缓存用户头像
            loginUser.getUser().setAvatar(base64Avatar);
            tokenService.setLoginUser(loginUser);
            return ajax;
        }
        return HttpResult.error("上传图片异常，请联系管理员");
    }
}
