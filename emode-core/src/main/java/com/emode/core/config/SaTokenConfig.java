package com.emode.core.config;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.jwt.StpLogicJwtForSimple;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.StpUtil;
import com.emode.common.constant.ErrorCodeConstant;
import com.emode.common.enums.str.UserType;
import com.emode.common.enums.str.YesOrNo;
import com.emode.common.exception.service.EModeServiceException;
import com.emode.common.model.LoginUser;
import com.emode.common.utils.LoginUtils;
import com.emode.common.utils.http.ServletUtil;
import com.emode.core.config.properties.SecurityProperties;
import com.emode.core.config.properties.TokenReNew;
import com.emode.core.satoken.PlusSaTokenDao;
import com.emode.core.satoken.SaPermissionImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @author zhl
 * sa-token 配置
 */
@Slf4j
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    /**
     * 首次登录强制改密期间，仅放行改密、基础信息和退出登录接口
     */
    private static final List<String> PASSWORD_CHANGE_ALLOWED_PATHS = Arrays.asList(
            "/sys-auth/user-detail-base",
            "/sys-user/update-password",
            "/sys-auth/logout");

    @Resource
    private SecurityProperties securityProperties;

    @Resource
    private TokenReNew tokenReNew;

    /**
     * 注册sa-token的拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册路由拦截器，自定义验证规则
        registry.addInterceptor(new SaInterceptor(handler -> SaRouter
                        // 获取所有的
                        .match("/**")
                        // 对未排除的路径进行检查
                        .check(r -> {
                            // 校验登录
                            StpUtil.checkLogin();
                            // 首次登录且未修改初始密码时仅允许改密相关接口
                            checkPasswordChangeRequired();
                            // 获取当前人用户类别
                            UserType userType = LoginUtils.getUserType();
                            if (UserType.MINI.equals(userType)) {
                                StpUtil.renewTimeout(tokenReNew.getMini()); // 更新过期时间
                            } else {
                                StpUtil.renewTimeout(tokenReNew.getPc()); // 更新过期时间
                            }
                        }))).addPathPatterns("/**")
                // 排除不需要拦截的路径
                .excludePathPatterns(securityProperties.getExcludes());
    }

    private void checkPasswordChangeRequired() {
        LoginUser loginUser = LoginUtils.getLoginUser();
        if (Objects.isNull(loginUser) || !YesOrNo.YES.equals(loginUser.getPasswordChangeRequired())) {
            return;
        }
        HttpServletRequest request = ServletUtil.getRequest();
        if (Objects.isNull(request)) {
            return;
        }
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (StringUtils.hasText(contextPath) && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }
        if (!PASSWORD_CHANGE_ALLOWED_PATHS.contains(path)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "首次登录请先修改初始密码");
        }
    }

    @Bean
    public StpLogic getStpLogicJwt() {
        // Sa-Token 整合 jwt (简单模式)
        return new StpLogicJwtForSimple();
    }

    /**
     * 权限接口实现
     */
    @Bean
    public StpInterface stpInterface() {
        return new SaPermissionImpl();
    }

    /**
     * 自定义dao层存储
     */
    @Bean
    public SaTokenDao saTokenDao() {
        return new PlusSaTokenDao();
    }

}
