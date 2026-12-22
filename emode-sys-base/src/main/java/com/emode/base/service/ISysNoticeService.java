package com.emode.base.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.base.model.dto.SysNoticeDTO;
import com.emode.base.model.query.SysNoticeQuery;

/**
 * @author zhl
 * @create 2024/8/6 16:19
 */
public interface ISysNoticeService {

    /**
     * 查询分页
     */
    IPage<SysNoticeDTO> selectPage(SysNoticeQuery query);

    /**
     * 根据当前人信息，查询最近广播通知
     */
    SysNoticeDTO selectLastBroadcastNotice();

    /**
     * 根据id查询详情数据
     */
    SysNoticeDTO selectById(Long noticeId);
}
