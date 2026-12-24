package com.emode.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.emode.base.entity.SysUserOpt;
import com.emode.base.mapper.SysUserOptMapper;
import com.emode.base.mapperstruct.SysUserOptStructMapper;
import com.emode.base.model.dto.SysUserOptDTO;
import com.emode.base.model.query.SysConfigQuery;
import com.emode.base.model.query.SysUserOptQuery;
import com.emode.base.service.ISysUserOptService;
import com.emode.common.utils.webmvc.IDGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2024/7/31 16:32
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserOptServiceImpl implements ISysUserOptService {

    private final SysUserOptMapper sysUserOptMapper;

    @Async
    @Override
    public void insertSysUserOpt(SysUserOptDTO dto) {
        dto.setId(IDGenerator.next());
        SysUserOpt sysUserOpt = SysUserOptStructMapper.INSTANCE.dto2Entity(dto);
        int b = sysUserOptMapper.insert(sysUserOpt);

        if (b <= 0) {
            log.error("操作日志记录失败");
        }
    }

    @Override
    public IPage<SysUserOptDTO> selectPage(SysUserOptQuery query) {
        return sysUserOptMapper.selectPage(query,query.build());
    }

    @Override
    public int deleteBefore(LocalDateTime cutoff) {
        LambdaQueryWrapper<SysUserOpt> wrapper = Wrappers.lambdaQuery(SysUserOpt.class);
        wrapper.lt(SysUserOpt::getOptTime, cutoff);
        return sysUserOptMapper.delete(wrapper);
    }
}
