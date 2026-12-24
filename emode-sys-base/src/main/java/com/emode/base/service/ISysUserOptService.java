package com.emode.base.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.base.model.dto.SysUserOptDTO;
import com.emode.base.model.query.SysUserOptQuery;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2024/7/31 16:30
 */
public interface ISysUserOptService {

    /**
     * 新增操作日志
     */
    void insertSysUserOpt(SysUserOptDTO dto);

    /**
     * 分页查询
     */
    IPage<SysUserOptDTO> selectPage(SysUserOptQuery query);

    /**
     * 删除指定时间之前的操作日志
     *
     * @param cutoff 截止时间
     * @return 删除条数
     */
    int deleteBefore(LocalDateTime cutoff);

}
