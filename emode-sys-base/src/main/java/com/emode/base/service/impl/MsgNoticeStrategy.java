package com.emode.base.service.impl;

import com.emode.base.model.dto.SysNoticeDTO;
import com.emode.base.service.AbstractNotice;
import com.emode.base.service.NoticeStrategy;
import org.springframework.stereotype.Service;

/**
 * @author zhl
 * @create 2024/8/6 16:16
 * 短信通知策略实现
 */
@Service
public class MsgNoticeStrategy extends AbstractNotice implements NoticeStrategy {
    @Override
    public void send(SysNoticeDTO sysNoticeDTO) {

    }
}
