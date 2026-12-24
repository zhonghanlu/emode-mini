package com.emode.web.controller.sys.auth;

import com.emode.auth.model.request.AuthLoginRequest;
import com.emode.auth.model.request.AuthRegisterRequest;
import com.emode.auth.model.vo.AuthUserDetailRouterVo;
import com.emode.auth.model.vo.AuthUserDetailVo;
import com.emode.biz.auth.SysUserBiz;
import com.emode.common.annotation.OptLog;
import com.emode.common.annotation.RateLimiter;
import com.emode.common.enums.LimitType;
import com.emode.common.model.LoginModel;
import com.emode.common.utils.webmvc.Restful;
import com.emode.core.config.properties.CaptchaProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @author zhl
 * @create 2024/7/17 10:10
 */
@Tag(name = "登录中心", description = "登录中心")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/sys-auth")
public class LoginController {

    private final SysUserBiz sysUserBiz;

    private final CaptchaProperties captchaProperties;

    @OptLog
    @RateLimiter(key = "sys-auth:login:", time = 60, count = 20, limitType = LimitType.IP)
    @Operation(summary = "账户密码登录", description = "密码使用sm-crypto sm2加密传输")
    @PostMapping("/login")
    public Restful<LoginModel> login(@RequestBody @Valid AuthLoginRequest request) {
        return Restful.OBJECT(sysUserBiz.login(request)).build();
    }

    @OptLog
    @Operation(summary = "登出")
    @PostMapping("/logout")
    public Restful<Void> logout() {
        sysUserBiz.logout();
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "注册", description = "密码使用sm-crypto sm2加密传输")
    @PostMapping("/register")
    public Restful<Void> register(@RequestBody @Valid AuthRegisterRequest request) {
        sysUserBiz.register(request);
        return Restful.SUCCESS().build();
    }

    @Operation(summary = "获取用户基本信息")
    @GetMapping("/user-detail-base")
    public Restful<AuthUserDetailVo> getUserInfoBase() {
        return Restful.OBJECT(sysUserBiz.getUserInfoBase()).build();
    }

    @Operation(summary = "获取用户基本路由信息")
    @GetMapping("/user-detail-router")
    public Restful<List<AuthUserDetailRouterVo>> getUserInfoRouter() {
        return Restful.OBJECT(sysUserBiz.getUserInfoRouter()).build();
    }

    @Operation(summary = "获取验证码是否开启")
    @GetMapping("/captcha-enable")
    public Restful<Boolean> getCodeEnable() {
        return Restful.OBJECT(captchaProperties.isEnabled()).build();
    }

}
