package com.senior.controller.system;

import javax.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.senior.common.base.HttpResult;
import com.senior.common.base.RegisterBody;
import com.senior.controller.BaseController;
import com.senior.service.SysRegisterService;

;

/**
 * 注册验证
 *
 *
 */
@RestController
public class SysRegisterController extends BaseController {
    @Resource
    private SysRegisterService registerService;

    @PostMapping("/register")
    public HttpResult register(@RequestBody RegisterBody user) {
        String msg = registerService.register(user);
        return StringUtils.isBlank(msg) ? success() : error(msg);
    }
}
