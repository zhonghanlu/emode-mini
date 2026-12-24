package com.emode.base.service.impl;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.config.SaTokenConfig;
import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.base.model.dto.OnlineUserDTO;
import com.emode.base.model.dto.ServerMonitorDTO;
import com.emode.base.model.query.OnlineUserQuery;
import com.emode.common.enums.str.UserType;
import com.emode.common.exception.service.EModeServiceException;
import com.emode.common.model.LoginUser;
import com.emode.common.utils.bean.SpringBean;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;

import java.lang.reflect.Field;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 系统监控服务测试：服务器信息、在线用户分页与强制下线
 */
class SysMonitorServiceImplTest {

    private static final String TOKEN_PREFIX = "Authorization:login:token:";

    private static final String TOKEN_SESSION_PREFIX = "Authorization:login:token-session:";

    private final SysMonitorServiceImpl sysMonitorService = new SysMonitorServiceImpl();

    @BeforeAll
    static void initRedisClient() throws Exception {
        // 初始化 RedisUtils 的静态 RedissonClient，避免单元测试依赖 Spring 容器
        ConfigurableListableBeanFactory beanFactory = mock(ConfigurableListableBeanFactory.class);
        when(beanFactory.getBean(RedissonClient.class)).thenReturn(mock(RedissonClient.class));
        Field beanFactoryField = SpringBean.class.getDeclaredField("beanFactory");
        beanFactoryField.setAccessible(true);
        beanFactoryField.set(null, beanFactory);
    }

    @Test
    @DisplayName("服务器监控信息返回主机、JVM、磁盘与 Redis 状态")
    void getServerInfoShouldReturnHostJvmDiskAndRedisStatus() {
        ServerMonitorDTO dto = sysMonitorService.getServerInfo();

        assertThat(dto.getHostName()).isNotBlank();
        assertThat(dto.getHostIp()).isNotBlank();
        assertThat(dto.getOsName()).isNotBlank();
        assertThat(dto.getOsArch()).isNotBlank();
        assertThat(dto.getJavaVersion()).isNotBlank();
        assertThat(dto.getJvmName()).isNotBlank();
        assertThat(dto.getCpuCount()).isPositive();
        assertThat(dto.getSystemCpuUsage()).isBetween(0D, 100D);
        assertThat(dto.getProcessCpuUsage()).isBetween(0D, 100D);
        assertThat(dto.getJvmTotalMemory()).isPositive();
        assertThat(dto.getJvmUsedMemory()).isNotNegative();
        assertThat(dto.getJvmFreeMemory()).isNotNegative();
        assertThat(dto.getJvmMaxMemory()).isPositive();
        assertThat(dto.getLiveThreadCount()).isPositive();
        assertThat(dto.getJvmStartTime()).isNotNull();
        assertThat(dto.getJvmUptime()).isNotNegative();
        assertThat(dto.getDiskTotal()).isPositive();
        assertThat(dto.getDiskUsable()).isNotNegative();
        assertThat(dto.getRedisConnected()).isFalse();
    }

    @Test
    @DisplayName("在线用户分页过滤过期/无效会话并按登录时间倒序")
    void selectPageShouldFilterInvalidTokensAndSortByLoginTimeDesc() {
        SaTokenDao saTokenDao = mock(SaTokenDao.class);
        SaSession adminSession = buildTokenSession(2000L, 1L, "admin", UserType.MANAGER);
        SaSession pcSession = buildTokenSession(1000L, 2L, "pcUser", UserType.PC);
        when(saTokenDao.getSession(TOKEN_SESSION_PREFIX + "tok-new")).thenReturn(adminSession);
        when(saTokenDao.getSession(TOKEN_SESSION_PREFIX + "tok-old")).thenReturn(pcSession);

        try (MockedStatic<SaManager> saManagerMock = mockStatic(SaManager.class);
             MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            saManagerMock.when(SaManager::getConfig)
                    .thenReturn(new SaTokenConfig().setTokenName("Authorization"));
            saManagerMock.when(SaManager::getSaTokenDao).thenReturn(saTokenDao);
            stpUtilMock.when(StpUtil::getLoginType).thenReturn("login");
            stpUtilMock.when(() -> StpUtil.searchTokenValue("", 0, -1, true)).thenReturn(Arrays.asList(
                    TOKEN_PREFIX + "tok-old",
                    TOKEN_PREFIX + "tok-new",
                    TOKEN_PREFIX + "tok-expired",
                    TOKEN_PREFIX + "tok-anonymous",
                    "Authorization:pc:token:tok-pc"
            ));
            stpUtilMock.when(() -> StpUtil.getTokenTimeout("tok-new")).thenReturn(3600L);
            stpUtilMock.when(() -> StpUtil.getTokenTimeout("tok-old")).thenReturn(1800L);
            stpUtilMock.when(() -> StpUtil.getTokenTimeout("tok-expired"))
                    .thenReturn(SaTokenDao.NOT_VALUE_EXPIRE);
            stpUtilMock.when(() -> StpUtil.getTokenTimeout("tok-anonymous")).thenReturn(600L);
            stpUtilMock.when(() -> StpUtil.getLoginIdByToken("tok-new")).thenReturn(1L);
            stpUtilMock.when(() -> StpUtil.getLoginIdByToken("tok-old")).thenReturn(2L);
            stpUtilMock.when(() -> StpUtil.getLoginIdByToken("tok-anonymous")).thenReturn(3L);

            IPage<OnlineUserDTO> page = sysMonitorService.selectPage(new OnlineUserQuery());

            assertThat(page.getTotal()).isEqualTo(3);
            assertThat(page.getRecords())
                    .extracting(OnlineUserDTO::getTokenId)
                    .containsExactly("tok-new", "tok-old", "tok-anonymous");
            OnlineUserDTO first = page.getRecords().get(0);
            assertThat(first.getUserId()).isEqualTo(1L);
            assertThat(first.getUsername()).isEqualTo("admin");
            assertThat(first.getUserType()).isEqualTo(UserType.MANAGER);
            assertThat(first.getLoginTime()).isNotNull();
            assertThat(first.getTimeoutSeconds()).isEqualTo(3600L);
            OnlineUserDTO anonymous = page.getRecords().get(2);
            assertThat(anonymous.getUsername()).isEqualTo("3");
            assertThat(anonymous.getLoginTime()).isNull();
        }
    }

    @Test
    @DisplayName("在线用户分页支持用户名模糊、用户类型过滤与分页")
    void selectPageShouldFilterByUsernameAndUserTypeAndPaginate() {
        SaTokenDao saTokenDao = mock(SaTokenDao.class);
        when(saTokenDao.getSession(TOKEN_SESSION_PREFIX + "tok-admin"))
                .thenReturn(buildTokenSession(3000L, 1L, "Admin", UserType.MANAGER));
        when(saTokenDao.getSession(TOKEN_SESSION_PREFIX + "tok-pc"))
                .thenReturn(buildTokenSession(2000L, 2L, "adminPc", UserType.PC));

        try (MockedStatic<SaManager> saManagerMock = mockStatic(SaManager.class);
             MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            saManagerMock.when(SaManager::getConfig)
                    .thenReturn(new SaTokenConfig().setTokenName("Authorization"));
            saManagerMock.when(SaManager::getSaTokenDao).thenReturn(saTokenDao);
            stpUtilMock.when(StpUtil::getLoginType).thenReturn("login");
            stpUtilMock.when(() -> StpUtil.searchTokenValue("", 0, -1, true)).thenReturn(Arrays.asList(
                    TOKEN_PREFIX + "tok-admin",
                    TOKEN_PREFIX + "tok-pc"
            ));
            stpUtilMock.when(() -> StpUtil.getTokenTimeout("tok-admin")).thenReturn(3600L);
            stpUtilMock.when(() -> StpUtil.getTokenTimeout("tok-pc")).thenReturn(3600L);
            stpUtilMock.when(() -> StpUtil.getLoginIdByToken("tok-admin")).thenReturn(1L);
            stpUtilMock.when(() -> StpUtil.getLoginIdByToken("tok-pc")).thenReturn(2L);

            OnlineUserQuery managerQuery = new OnlineUserQuery();
            managerQuery.setUsername(" adm ");
            managerQuery.setUserType(UserType.MANAGER);
            managerQuery.setPageNum(1);
            managerQuery.setPageSize(1);

            IPage<OnlineUserDTO> managerPage = sysMonitorService.selectPage(managerQuery);

            assertThat(managerPage.getTotal()).isEqualTo(1);
            assertThat(managerPage.getRecords())
                    .extracting(OnlineUserDTO::getTokenId)
                    .containsExactly("tok-admin");

            OnlineUserQuery secondPageQuery = new OnlineUserQuery();
            secondPageQuery.setUsername("ADMIN");
            secondPageQuery.setPageNum(2);
            secondPageQuery.setPageSize(1);

            IPage<OnlineUserDTO> secondPage = sysMonitorService.selectPage(secondPageQuery);

            assertThat(secondPage.getTotal()).isEqualTo(2);
            assertThat(secondPage.getRecords())
                    .extracting(OnlineUserDTO::getTokenId)
                    .containsExactly("tok-pc");
        }
    }

    @Test
    @DisplayName("在线用户查询无有效 token 时返回空分页")
    void selectPageShouldReturnEmptyWhenNoTokenExists() {
        try (MockedStatic<SaManager> saManagerMock = mockStatic(SaManager.class);
             MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            saManagerMock.when(SaManager::getConfig)
                    .thenReturn(new SaTokenConfig().setTokenName("Authorization"));
            saManagerMock.when(SaManager::getSaTokenDao).thenReturn(mock(SaTokenDao.class));
            stpUtilMock.when(StpUtil::getLoginType).thenReturn("login");
            stpUtilMock.when(() -> StpUtil.searchTokenValue("", 0, -1, true)).thenReturn(null);

            IPage<OnlineUserDTO> page = sysMonitorService.selectPage(new OnlineUserQuery());

            assertThat(page.getTotal()).isZero();
            assertThat(page.getRecords()).isEmpty();
        }
    }

    @Test
    @DisplayName("强制下线校验空标识、当前会话与不存在的会话")
    void kickoutShouldRejectBlankCurrentAndMissingToken() {
        assertThatThrownBy(() -> sysMonitorService.kickout(" "))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("会话标识不可为空");

        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getTokenValue).thenReturn("current-token");

            assertThatThrownBy(() -> sysMonitorService.kickout("current-token"))
                    .isInstanceOf(EModeServiceException.class)
                    .hasMessage("不能强制下线当前登录会话");

            stpUtilMock.when(() -> StpUtil.getLoginIdByToken("missing-token")).thenReturn(null);

            assertThatThrownBy(() -> sysMonitorService.kickout("missing-token"))
                    .isInstanceOf(EModeServiceException.class)
                    .hasMessage("当前会话不存在或已下线");

            stpUtilMock.verify(() -> StpUtil.kickoutByTokenValue(anyString()), never());
        }
    }

    @Test
    @DisplayName("强制下线有效会话时调用 Sa-Token 踢人")
    void kickoutShouldKickoutValidToken() {
        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getTokenValue).thenReturn("current-token");
            stpUtilMock.when(() -> StpUtil.getLoginIdByToken("other-token")).thenReturn(2L);

            sysMonitorService.kickout("other-token");

            stpUtilMock.verify(() -> StpUtil.kickoutByTokenValue("other-token"));
        }
    }

    private SaSession buildTokenSession(long createTime, Long userId, String username, UserType userType) {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(userId);
        loginUser.setUsername(username);
        loginUser.setUserType(userType);
        return new SaSession(TOKEN_SESSION_PREFIX + "session")
                .setCreateTime(createTime)
                .set("loginUser", loginUser);
    }
}
