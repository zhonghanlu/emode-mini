package com.emode.biz.auth;

import com.emode.base.model.dto.SysUserOptDTO;
import com.emode.base.service.ISysUserOptService;
import com.emode.common.event.OptLogEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 操作日志事件监听：将框架层发布的操作日志事件转换为系统操作日志落库
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SysUserOptEventListener {

    private final ISysUserOptService sysUserOptService;

    @EventListener
    public void onOptLog(OptLogEvent event) {
        try {
            SysUserOptDTO dto = new SysUserOptDTO();
            dto.setRequestId(event.getRequestId());
            dto.setUsername(event.getUsername());
            dto.setOptIp(event.getOptIp());
            dto.setOptAddress(event.getOptAddress());
            dto.setBrowser(event.getBrowser());
            dto.setSystemOs(event.getSystemOs());
            dto.setOptMethod(event.getOptMethod());
            dto.setOptUrl(event.getOptUrl());
            dto.setOptBody(event.getOptBody());
            dto.setOptStatus(event.getOptStatus());
            dto.setOptTime(event.getOptTime());
            sysUserOptService.insertSysUserOpt(dto);
        } catch (Exception e) {
            log.error("操作日志事件处理失败:{}", e.getMessage());
        }
    }
}
