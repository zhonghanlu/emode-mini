package com.emode.base.service.impl;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.base.model.dto.OnlineUserDTO;
import com.emode.base.model.dto.ServerMonitorDTO;
import com.emode.base.model.query.OnlineUserQuery;
import com.emode.base.service.ISysMonitorService;
import com.emode.common.constant.ErrorCodeConstant;
import com.emode.common.enums.str.UserType;
import com.emode.common.exception.service.EModeServiceException;
import com.emode.common.model.LoginUser;
import com.emode.common.utils.redis.RedisUtils;
import com.sun.management.OperatingSystemMXBean;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.net.InetAddress;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * 系统监控服务
 *
 * @author zhl
 */
@Slf4j
@Service
public class SysMonitorServiceImpl implements ISysMonitorService {

    private static final String LOGIN_USER_KEY = "loginUser";

    @Override
    public ServerMonitorDTO getServerInfo() {
        ServerMonitorDTO dto = new ServerMonitorDTO();
        // 主机信息
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            dto.setHostName(localHost.getHostName());
            dto.setHostIp(localHost.getHostAddress());
        } catch (Exception e) {
            dto.setHostName("unknown");
            dto.setHostIp("unknown");
        }
        dto.setOsName(System.getProperty("os.name"));
        dto.setOsArch(System.getProperty("os.arch"));
        dto.setOsVersion(System.getProperty("os.version"));
        dto.setJavaVersion(System.getProperty("java.version"));
        dto.setJavaVendor(System.getProperty("java.vendor"));
        dto.setJvmName(System.getProperty("java.vm.name"));

        // CPU 与内存
        dto.setCpuCount(Runtime.getRuntime().availableProcessors());
        dto.setSystemCpuUsage(readSystemCpuUsage());
        dto.setProcessCpuUsage(readProcessCpuUsage());

        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        dto.setJvmTotalMemory(totalMemory);
        dto.setJvmFreeMemory(freeMemory);
        dto.setJvmUsedMemory(totalMemory - freeMemory);
        dto.setJvmMaxMemory(runtime.maxMemory());

        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        dto.setLiveThreadCount(threadMXBean.getThreadCount());
        dto.setJvmStartTime(LocalDateTime.ofInstant(
                Instant.ofEpochMilli(ManagementFactory.getRuntimeMXBean().getStartTime()), ZoneId.systemDefault()));
        dto.setJvmUptime(ManagementFactory.getRuntimeMXBean().getUptime());

        // 磁盘信息
        File disk = new File(".");
        dto.setDiskTotal(disk.getTotalSpace());
        dto.setDiskUsable(disk.getUsableSpace());

        // Redis 连接状态
        dto.setRedisConnected(pingRedis());
        return dto;
    }

    @Override
    public IPage<OnlineUserDTO> selectPage(OnlineUserQuery query) {
        List<OnlineUserDTO> onlineUsers = listOnlineUsers(query);
        onlineUsers.sort(Comparator.comparing(OnlineUserDTO::getLoginTime,
                Comparator.nullsLast(Comparator.reverseOrder())));

        IPage<OnlineUserDTO> page = query.build();
        int total = onlineUsers.size();
        int from = (int) Math.min(page.offset(), total);
        int to = (int) Math.min(from + Math.max(page.getSize(), 0), total);
        page.setTotal(total);
        return page.setRecords(new ArrayList<>(onlineUsers.subList(from, to)));
    }

    @Override
    public void kickout(String tokenId) {
        if (StringUtils.isBlank(tokenId)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "会话标识不可为空");
        }
        if (tokenId.equals(StpUtil.getTokenValue())) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "不能强制下线当前登录会话");
        }
        if (Objects.isNull(StpUtil.getLoginIdByToken(tokenId))) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前会话不存在或已下线");
        }
        StpUtil.kickoutByTokenValue(tokenId);
    }

    /**
     * 查询当前所有有效登录会话
     */
    private List<OnlineUserDTO> listOnlineUsers(OnlineUserQuery query) {
        String tokenPrefix = SaManager.getConfig().getTokenName() + ":" + StpUtil.getLoginType() + ":token:";
        String tokenSessionPrefix = SaManager.getConfig().getTokenName() + ":" + StpUtil.getLoginType()
                + ":token-session:";
        SaTokenDao saTokenDao = SaManager.getSaTokenDao();

        List<String> tokenKeys = StpUtil.searchTokenValue("", 0, -1, true);
        if (Objects.isNull(tokenKeys) || tokenKeys.isEmpty()) {
            return new ArrayList<>();
        }

        List<OnlineUserDTO> onlineUsers = new ArrayList<>();
        for (String tokenKey : tokenKeys) {
            if (!tokenKey.startsWith(tokenPrefix)) {
                continue;
            }
            String tokenValue = tokenKey.substring(tokenPrefix.length());
            long timeout = StpUtil.getTokenTimeout(tokenValue);
            if (timeout == SaTokenDao.NOT_VALUE_EXPIRE) {
                continue;
            }
            Object loginId = StpUtil.getLoginIdByToken(tokenValue);
            if (Objects.isNull(loginId)) {
                continue;
            }
            SaSession tokenSession = saTokenDao.getSession(tokenSessionPrefix + tokenValue);
            LoginUser loginUser = Objects.isNull(tokenSession)
                    ? null : (LoginUser) tokenSession.get(LOGIN_USER_KEY);
            OnlineUserDTO onlineUser = buildOnlineUser(tokenValue, loginId, tokenSession, loginUser);
            if (matchQuery(onlineUser, query)) {
                onlineUsers.add(onlineUser);
            }
        }
        return onlineUsers;
    }

    private OnlineUserDTO buildOnlineUser(String tokenValue, Object loginId, SaSession tokenSession,
                                          LoginUser loginUser) {
        OnlineUserDTO dto = new OnlineUserDTO();
        dto.setTokenId(tokenValue);
        dto.setTimeoutSeconds(StpUtil.getTokenTimeout(tokenValue));
        if (Objects.nonNull(loginUser)) {
            dto.setUserId(loginUser.getUserId());
            dto.setUsername(loginUser.getUsername());
            dto.setUserType(loginUser.getUserType());
        } else {
            dto.setUsername(String.valueOf(loginId));
        }
        if (Objects.nonNull(tokenSession) && tokenSession.getCreateTime() > 0) {
            dto.setLoginTime(LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(tokenSession.getCreateTime()), ZoneId.systemDefault()));
        }
        return dto;
    }

    private boolean matchQuery(OnlineUserDTO onlineUser, OnlineUserQuery query) {
        if (StringUtils.isNotBlank(query.getUsername())
                && (Objects.isNull(onlineUser.getUsername())
                || !onlineUser.getUsername().toLowerCase(Locale.ROOT)
                .contains(query.getUsername().trim().toLowerCase(Locale.ROOT)))) {
            return false;
        }
        UserType userType = query.getUserType();
        return Objects.isNull(userType) || userType.equals(onlineUser.getUserType());
    }

    /**
     * 读取系统 CPU 使用率，不可用时返回 0
     */
    private Double readSystemCpuUsage() {
        try {
            Object osBean = ManagementFactory.getOperatingSystemMXBean();
            if (osBean instanceof OperatingSystemMXBean) {
                double load = ((OperatingSystemMXBean) osBean).getSystemCpuLoad();
                return percent(load);
            }
        } catch (Exception e) {
            log.debug("读取系统 CPU 使用率失败：{}", e.getMessage());
        }
        return 0D;
    }

    /**
     * 读取当前进程 CPU 使用率，不可用时返回 0
     */
    private Double readProcessCpuUsage() {
        try {
            Object osBean = ManagementFactory.getOperatingSystemMXBean();
            if (osBean instanceof OperatingSystemMXBean) {
                double load = ((OperatingSystemMXBean) osBean).getProcessCpuLoad();
                return percent(load);
            }
        } catch (Exception e) {
            log.debug("读取进程 CPU 使用率失败：{}", e.getMessage());
        }
        return 0D;
    }

    private Double percent(double load) {
        if (load < 0) {
            return 0D;
        }
        return Math.round(load * 10000) / 100.0;
    }

    private boolean pingRedis() {
        try {
            return RedisUtils.getClient().getNodesGroup().pingAll();
        } catch (Exception e) {
            log.warn("Redis 连接检查失败：{}", e.getMessage());
            return false;
        }
    }
}
