package com.emode.biz.auth;

import cn.dev33.satoken.stp.StpUtil;
import com.emode.auth.model.dto.AuthUserDTO;
import com.emode.auth.model.edit.AuthUserPasswordEdit;
import com.emode.auth.model.request.AuthLoginRequest;
import com.emode.auth.model.request.AuthRegisterRequest;
import com.emode.auth.service.IAuthPermissionService;
import com.emode.auth.service.IAuthRoleService;
import com.emode.auth.service.IAuthUserService;
import com.emode.base.model.dto.SysLoginOptDTO;
import com.emode.base.service.ISysLoginOptService;
import com.emode.common.constant.ErrorCodeConstant;
import com.emode.common.constant.LoginConstant;
import com.emode.common.constant.RedisConstant;
import com.emode.common.enums.str.Device;
import com.emode.common.enums.str.LoginOptType;
import com.emode.common.enums.str.UserType;
import com.emode.common.enums.str.YesOrNo;
import com.emode.common.exception.service.EModeServiceException;
import com.emode.common.model.LoginModel;
import com.emode.common.model.LoginUser;
import com.emode.common.utils.LoginUtils;
import com.emode.common.utils.SmCryptoUtil;
import com.emode.common.utils.SmHutoolUtil;
import com.emode.common.utils.bean.SpringBean;
import com.emode.common.utils.http.ServletUtil;
import com.emode.common.utils.redis.RedisUtils;
import com.emode.core.config.properties.CaptchaProperties;
import com.emode.core.config.properties.LoginSecurityProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 登录业务测试：验证码校验、失败计数锁定与初始密码提示标记
 */
@ExtendWith(MockitoExtension.class)
class SysUserBizTest {

    private static final String FAIL_KEY = RedisConstant.LOGIN_FAIL_KEY + "manager:admin";

    private static final String LOCK_KEY = RedisConstant.LOGIN_LOCK_KEY + "manager:admin";

    @Mock
    private IAuthUserService authUserService;

    @Mock
    private ISysLoginOptService loginOptService;

    @Mock
    private IAuthPermissionService authPermissionService;

    @Mock
    private IAuthRoleService authRoleService;

    private CaptchaProperties captchaProperties;

    private SysUserBiz sysUserBiz;

    private MockedStatic<RedisUtils> redisUtilsMock;

    private MockedStatic<SmHutoolUtil> smHutoolUtilMock;

    private MockedStatic<ServletUtil> servletUtilMock;

    @BeforeAll
    static void initRedisClient() throws Exception {
        // 初始化 RedisUtils 的静态 RedissonClient，避免单元测试依赖 Spring 容器
        ConfigurableListableBeanFactory beanFactory = mock(ConfigurableListableBeanFactory.class);
        when(beanFactory.getBean(RedissonClient.class)).thenReturn(mock(RedissonClient.class));
        Field beanFactoryField = SpringBean.class.getDeclaredField("beanFactory");
        beanFactoryField.setAccessible(true);
        beanFactoryField.set(null, beanFactory);
    }

    @BeforeEach
    void setUp() {
        captchaProperties = new CaptchaProperties();
        captchaProperties.setEnabled(false);
        LoginSecurityProperties loginSecurityProperties = new LoginSecurityProperties();
        loginSecurityProperties.setMaxFailCount(3);
        loginSecurityProperties.setLockMinutes(15);
        sysUserBiz = new SysUserBiz(authUserService, captchaProperties, loginOptService,
                authPermissionService, authRoleService, loginSecurityProperties);
        redisUtilsMock = mockStatic(RedisUtils.class);
        smHutoolUtilMock = mockStatic(SmHutoolUtil.class);
        servletUtilMock = mockStatic(ServletUtil.class);
    }

    @AfterEach
    void tearDown() {
        servletUtilMock.close();
        smHutoolUtilMock.close();
        redisUtilsMock.close();
    }

    @Test
    @DisplayName("登录端类型为空时拒绝登录")
    void loginShouldRejectMissingUserType() {
        AuthLoginRequest request = new AuthLoginRequest();
        request.setUsername("admin");
        request.setPassword("cipher");

        assertThatThrownBy(() -> sysUserBiz.login(request))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("登录端类型不能为空")
                .extracting("code")
                .isEqualTo(ErrorCodeConstant.PARAM_ERROR);
        verifyNoInteractions(authUserService, loginOptService);
    }

    @Test
    @DisplayName("账号锁定期间直接拒绝登录并记录锁定日志")
    void loginShouldRejectLockedAccount() {
        AuthLoginRequest request = buildLoginRequest("Admin", "cipher");
        redisUtilsMock.when(() -> RedisUtils.getTimeToLive(LOCK_KEY)).thenReturn(600000L);

        assertThatThrownBy(() -> sysUserBiz.login(request))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("登录失败次数过多，请10分钟后再试");

        SysLoginOptDTO optDTO = captureSingleLoginOpt();
        assertThat(optDTO.getUsername()).isEqualTo("Admin");
        assertThat(optDTO.getOptType()).isEqualTo(LoginOptType.LOGIN);
        assertThat(optDTO.getStatus()).isEqualTo(YesOrNo.NO);
        assertThat(optDTO.getOptMsg()).isEqualTo(LoginConstant.ACCOUNT_LOCKED);
        verifyNoInteractions(authUserService);
    }

    @Test
    @DisplayName("验证码开启时缺少验证码拒绝登录")
    void loginShouldRejectMissingCaptcha() {
        captchaProperties.setEnabled(true);
        AuthLoginRequest request = buildLoginRequest("admin", "cipher");

        assertThatThrownBy(() -> sysUserBiz.login(request))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("验证码不能为空")
                .extracting("code")
                .isEqualTo(ErrorCodeConstant.PARAM_ERROR);
        verifyNoInteractions(authUserService);
    }

    @Test
    @DisplayName("验证码已过期拒绝登录")
    void loginShouldRejectExpiredCaptcha() {
        captchaProperties.setEnabled(true);
        AuthLoginRequest request = buildLoginRequest("admin", "cipher");
        request.setUuid("uuid-1");
        request.setCode("abcd");
        redisUtilsMock.when(() -> RedisUtils.getCacheObject(RedisConstant.CAPTCHA_CODE_KEY + "uuid-1"))
                .thenReturn(null);

        assertThatThrownBy(() -> sysUserBiz.login(request))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("验证码已失效");
        verifyNoInteractions(authUserService);
    }

    @Test
    @DisplayName("验证码不匹配拒绝登录")
    void loginShouldRejectWrongCaptcha() {
        captchaProperties.setEnabled(true);
        AuthLoginRequest request = buildLoginRequest("admin", "cipher");
        request.setUuid("uuid-1");
        request.setCode("abcd");
        redisUtilsMock.when(() -> RedisUtils.getCacheObject(RedisConstant.CAPTCHA_CODE_KEY + "uuid-1"))
                .thenReturn("wxyz");

        assertThatThrownBy(() -> sysUserBiz.login(request))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("验证码有误");
        verifyNoInteractions(authUserService);
    }

    @Test
    @DisplayName("账号不存在时累加失败次数并记录日志")
    void loginShouldRecordFailureWhenUserNotFound() {
        AuthLoginRequest request = buildLoginRequest("ghost", "cipher");
        String failKey = RedisConstant.LOGIN_FAIL_KEY + "manager:ghost";
        when(authUserService.getUserByUsernameAndUserType("ghost", UserType.MANAGER)).thenReturn(null);
        redisUtilsMock.when(() -> RedisUtils.getCacheObject(failKey)).thenReturn(null);

        assertThatThrownBy(() -> sysUserBiz.login(request))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("用户名或密码错误");

        redisUtilsMock.verify(() -> RedisUtils.setCacheObject(failKey, 1, Duration.ofMinutes(15)));
        redisUtilsMock.verify(() -> RedisUtils.setCacheObject(
                eq(RedisConstant.LOGIN_LOCK_KEY + "manager:ghost"), any(), any(Duration.class)), never());
        SysLoginOptDTO optDTO = captureSingleLoginOpt();
        assertThat(optDTO.getStatus()).isEqualTo(YesOrNo.NO);
        assertThat(optDTO.getOptMsg()).isEqualTo(LoginConstant.ACCOUNT_PASSWORD_ERROR);
    }

    @Test
    @DisplayName("失败次数达到阈值后锁定账号")
    void loginShouldLockAccountWhenFailureThresholdReached() {
        AuthLoginRequest request = buildLoginRequest("admin", "cipher");
        when(authUserService.getUserByUsernameAndUserType("admin", UserType.MANAGER)).thenReturn(null);
        redisUtilsMock.when(() -> RedisUtils.getCacheObject(FAIL_KEY)).thenReturn(2);

        assertThatThrownBy(() -> sysUserBiz.login(request))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("登录失败次数过多，请15分钟后再试");

        redisUtilsMock.verify(() -> RedisUtils.setCacheObject(LOCK_KEY, "1", Duration.ofMinutes(15)));
        redisUtilsMock.verify(() -> RedisUtils.deleteObject(FAIL_KEY));
        SysLoginOptDTO optDTO = captureSingleLoginOpt();
        assertThat(optDTO.getStatus()).isEqualTo(YesOrNo.NO);
        assertThat(optDTO.getOptMsg()).isEqualTo(LoginConstant.ACCOUNT_LOCKED);
    }

    @Test
    @DisplayName("密码错误时累加失败次数并记录失败日志")
    void loginShouldRecordFailureWhenPasswordWrong() {
        AuthLoginRequest request = buildLoginRequest("admin", "cipher");
        when(authUserService.getUserByUsernameAndUserType("admin", UserType.MANAGER))
                .thenReturn(buildAuthUser("admin", "123456", YesOrNo.YES));
        redisUtilsMock.when(() -> RedisUtils.getCacheObject(FAIL_KEY)).thenReturn(null);
        smHutoolUtilMock.when(() -> SmHutoolUtil.sm2DecryptStr("cipher")).thenReturn("wrong-password");

        assertThatThrownBy(() -> sysUserBiz.login(request))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("用户名或密码错误");

        redisUtilsMock.verify(() -> RedisUtils.setCacheObject(FAIL_KEY, 1, Duration.ofMinutes(15)));
        SysLoginOptDTO optDTO = captureSingleLoginOpt();
        assertThat(optDTO.getOptMsg()).isEqualTo(LoginConstant.ACCOUNT_PASSWORD_ERROR);
    }

    @Test
    @DisplayName("登录成功返回 token 与初始密码提示标记，并清理失败计数和验证码")
    void loginShouldReturnTokenAndResetFailuresOnSuccess() {
        captchaProperties.setEnabled(true);
        AuthLoginRequest request = buildLoginRequest("admin", "cipher");
        request.setUuid("uuid-1");
        request.setCode("abcd");
        AuthUserDTO authUser = buildAuthUser("admin", "123456", YesOrNo.YES);
        when(authUserService.getUserByUsernameAndUserType("admin", UserType.MANAGER)).thenReturn(authUser);
        when(authUserService.getUserPermissionByIdForSet(1L))
                .thenReturn(new LinkedHashSet<>(Arrays.asList("*:*:*", "system:user:list")));
        when(authUserService.getUserRoleByIdForSet(1L))
                .thenReturn(new LinkedHashSet<>(Collections.singletonList("superAdmin")));
        redisUtilsMock.when(() -> RedisUtils.getCacheObject(RedisConstant.CAPTCHA_CODE_KEY + "uuid-1"))
                .thenReturn("abcd");
        smHutoolUtilMock.when(() -> SmHutoolUtil.sm2DecryptStr("cipher")).thenReturn("123456");

        try (MockedStatic<LoginUtils> loginUtilsMock = mockStatic(LoginUtils.class);
             MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getTokenValue).thenReturn("token-123");

            LoginModel loginModel = sysUserBiz.login(request);

            assertThat(loginModel.getToken()).isEqualTo("token-123");
            assertThat(loginModel.getPasswordChangeRequired()).isEqualTo(YesOrNo.YES);
            ArgumentCaptor<LoginUser> loginUserCaptor = ArgumentCaptor.forClass(LoginUser.class);
            loginUtilsMock.verify(() -> LoginUtils.loginByDevice(
                    loginUserCaptor.capture(), eq(UserType.MANAGER), eq(Device.PC)));
            LoginUser loginUser = loginUserCaptor.getValue();
            assertThat(loginUser.getUserId()).isEqualTo(1L);
            assertThat(loginUser.getUsername()).isEqualTo("admin");
            assertThat(loginUser.getUserType()).isEqualTo(UserType.MANAGER);
            assertThat(loginUser.getPasswordChangeRequired()).isEqualTo(YesOrNo.YES);
            assertThat(loginUser.getMenuPermission()).containsExactly("*:*:*", "system:user:list");
            assertThat(loginUser.getRolePermission()).containsExactly("superAdmin");
        }

        redisUtilsMock.verify(() -> RedisUtils.deleteObject(FAIL_KEY));
        redisUtilsMock.verify(() -> RedisUtils.deleteObject(LOCK_KEY));
        redisUtilsMock.verify(() -> RedisUtils.deleteObject(RedisConstant.CAPTCHA_CODE_KEY + "uuid-1"));
        SysLoginOptDTO optDTO = captureSingleLoginOpt();
        assertThat(optDTO.getStatus()).isEqualTo(YesOrNo.YES);
        assertThat(optDTO.getOptMsg()).isEqualTo(LoginConstant.LOGIN_SUCCESS);
    }

    @Test
    @DisplayName("改密标记为空时默认无需提示修改初始密码")
    void loginShouldDefaultPasswordChangeRequiredToNo() {
        AuthLoginRequest request = buildSuccessRequest(null);

        try (MockedStatic<LoginUtils> loginUtilsMock = mockStatic(LoginUtils.class);
             MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getTokenValue).thenReturn("token-456");

            LoginModel loginModel = sysUserBiz.login(request);

            assertThat(loginModel.getPasswordChangeRequired()).isEqualTo(YesOrNo.NO);
            ArgumentCaptor<LoginUser> loginUserCaptor = ArgumentCaptor.forClass(LoginUser.class);
            loginUtilsMock.verify(() -> LoginUtils.loginByDevice(
                    loginUserCaptor.capture(), eq(UserType.MANAGER), eq(Device.PC)));
            assertThat(loginUserCaptor.getValue().getPasswordChangeRequired()).isEqualTo(YesOrNo.NO);
        }
    }

    @Test
    @DisplayName("修改密码成功后清理会话中的初始密码提示标记")
    void updatePasswordShouldClearPasswordChangeRequiredInSession() {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(7L);
        loginUser.setPasswordChangeRequired(YesOrNo.YES);
        AuthUserPasswordEdit edit = new AuthUserPasswordEdit();
        edit.setId(999L);

        try (MockedStatic<LoginUtils> loginUtilsMock = mockStatic(LoginUtils.class)) {
            loginUtilsMock.when(LoginUtils::getUserId).thenReturn(7L);
            loginUtilsMock.when(LoginUtils::getLoginUser).thenReturn(loginUser);

            sysUserBiz.updatePassword(edit);

            assertThat(edit.getId()).isEqualTo(7L);
            verify(authUserService).updatePassword(edit);
            assertThat(loginUser.getPasswordChangeRequired()).isEqualTo(YesOrNo.NO);
            loginUtilsMock.verify(() -> LoginUtils.setLoginUser(loginUser));
        }
    }

    @Test
    @DisplayName("注册用户默认无需提示修改初始密码")
    void registerShouldSetPasswordChangeRequiredNo() {
        AuthRegisterRequest request = new AuthRegisterRequest();
        request.setUsername("newUser");
        request.setPassword("cipher");
        request.setNickname("新用户");
        request.setPhone("13812345678");
        request.setUserType(UserType.PC);
        smHutoolUtilMock.when(() -> SmHutoolUtil.sm2DecryptStr("cipher")).thenReturn("abc123");

        sysUserBiz.register(request);

        ArgumentCaptor<AuthUserDTO> captor = ArgumentCaptor.forClass(AuthUserDTO.class);
        verify(authUserService).insert(captor.capture());
        AuthUserDTO authUserDTO = captor.getValue();
        assertThat(authUserDTO.getUsername()).isEqualTo("newUser");
        assertThat(authUserDTO.getPassword()).isEqualTo(SmCryptoUtil.doHashValue("abc123"));
        assertThat(authUserDTO.getPasswordChangeRequired()).isEqualTo(YesOrNo.NO);
    }

    private AuthLoginRequest buildLoginRequest(String username, String password) {
        AuthLoginRequest request = new AuthLoginRequest();
        request.setUsername(username);
        request.setPassword(password);
        request.setUserType(UserType.MANAGER);
        request.setDeviceBy(Device.PC);
        return request;
    }

    private AuthUserDTO buildAuthUser(String username, String rawPassword, YesOrNo passwordChangeRequired) {
        AuthUserDTO authUser = new AuthUserDTO();
        authUser.setId(1L);
        authUser.setUsername(username);
        authUser.setPassword(SmCryptoUtil.doHashValue(rawPassword));
        authUser.setUserType(UserType.MANAGER);
        authUser.setPasswordChangeRequired(passwordChangeRequired);
        return authUser;
    }

    private AuthLoginRequest buildSuccessRequest(YesOrNo passwordChangeRequired) {
        AuthLoginRequest request = buildLoginRequest("admin", "cipher");
        when(authUserService.getUserByUsernameAndUserType("admin", UserType.MANAGER))
                .thenReturn(buildAuthUser("admin", "123456", passwordChangeRequired));
        when(authUserService.getUserPermissionByIdForSet(1L))
                .thenReturn(new LinkedHashSet<>(Collections.singletonList("*:*:*")));
        when(authUserService.getUserRoleByIdForSet(1L))
                .thenReturn(new LinkedHashSet<>(Collections.singletonList("superAdmin")));
        smHutoolUtilMock.when(() -> SmHutoolUtil.sm2DecryptStr("cipher")).thenReturn("123456");
        return request;
    }

    private SysLoginOptDTO captureSingleLoginOpt() {
        ArgumentCaptor<SysLoginOptDTO> captor = ArgumentCaptor.forClass(SysLoginOptDTO.class);
        verify(loginOptService).addLoginOptInfo(captor.capture());
        return captor.getValue();
    }
}
