package com.emode.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.emode.base.entity.SysLoginOpt;
import com.emode.base.mapper.SysLoginOptMapper;
import com.emode.base.model.dto.SysLoginOptDTO;
import com.emode.base.model.dto.SysLoginOptInfoDTO;
import com.emode.base.model.query.SysLoginOptQuery;
import com.emode.base.service.ISysLoginOptService;
import com.emode.common.utils.AddressByIpUtil;
import com.emode.common.utils.http.ServletUtil;
import com.emode.common.utils.webmvc.IDGenerator;
import eu.bitwalker.useragentutils.UserAgent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2024/7/18 15:31
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysLoginOptServiceImpl implements ISysLoginOptService {

    /**
     * 审计日志独立 logger（logback 输出到 audit.log）
     */
    private static final Logger AUDIT_LOG = LoggerFactory.getLogger("com.emode.audit");

    private final SysLoginOptMapper sysLoginOptMapper;

    @Async
    @Override
    public void addLoginOptInfo(SysLoginOptDTO dto) {
        SysLoginOpt sysLoginOpt = new SysLoginOpt();
        final HttpServletRequest request = dto.getRequest();
        UserAgent userAgent = UserAgent.parseUserAgentString(request.getHeader("User-Agent"));

        // 获取浏览器信息
        String browserName = userAgent.getBrowser().getName();
        // 获取系统信息
        String systemOs = userAgent.getOperatingSystem().getName();
        // 获取ip
        String clientIP = ServletUtil.getClientIP(request);
        // 获取地址信息
        String region = AddressByIpUtil.getIpPossessionByFile(clientIP);

        // 封装信息
        sysLoginOpt.setId(IDGenerator.next());
        sysLoginOpt.setUsername(dto.getUsername());
        sysLoginOpt.setOptIp(clientIP);
        sysLoginOpt.setOptAddress(region);
        sysLoginOpt.setBrowser(browserName);
        sysLoginOpt.setSystemOs(systemOs);
        sysLoginOpt.setStatus(dto.getStatus());
        sysLoginOpt.setOptType(dto.getOptType());
        sysLoginOpt.setOptMsg(dto.getOptMsg());
        sysLoginOpt.setOptTime(LocalDateTime.now());

        try {
            sysLoginOptMapper.insert(sysLoginOpt);
            AUDIT_LOG.info("登录审计 username={} optType={} status={} ip={} address={} msg={}",
                    sysLoginOpt.getUsername(), sysLoginOpt.getOptType(), sysLoginOpt.getStatus(),
                    sysLoginOpt.getOptIp(), sysLoginOpt.getOptAddress(), sysLoginOpt.getOptMsg());
        } catch (Exception e) {
            log.error("记录登录操作信息异常，username:{}", e.getMessage());
        }
    }

    @Override
    public IPage<SysLoginOptInfoDTO> selectPage(SysLoginOptQuery query) {
        return sysLoginOptMapper.selectPage(query, query.build());
    }

    @Override
    public int deleteBefore(LocalDateTime cutoff) {
        LambdaQueryWrapper<SysLoginOpt> wrapper = Wrappers.lambdaQuery(SysLoginOpt.class);
        wrapper.lt(SysLoginOpt::getOptTime, cutoff);
        return sysLoginOptMapper.delete(wrapper);
    }

}
