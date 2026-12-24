package com.emode.biz.base;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.base.mapperstruct.SysMonitorStructMapper;
import com.emode.base.model.dto.OnlineUserDTO;
import com.emode.base.model.dto.ServerMonitorDTO;
import com.emode.base.model.query.OnlineUserQuery;
import com.emode.base.model.vo.OnlineUserVo;
import com.emode.base.model.vo.ServerMonitorVo;
import com.emode.base.service.ISysMonitorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 系统监控业务编排
 *
 * @author zhl
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SysMonitorBiz {

    private final ISysMonitorService sysMonitorService;

    /**
     * 服务器监控信息
     */
    public ServerMonitorVo serverInfo() {
        ServerMonitorDTO dto = sysMonitorService.getServerInfo();
        return SysMonitorStructMapper.INSTANCE.serverDto2Vo(dto);
    }

    /**
     * 分页
     */
    public IPage<OnlineUserVo> page(OnlineUserQuery query) {
        IPage<OnlineUserDTO> page = sysMonitorService.selectPage(query);
        return page.convert(SysMonitorStructMapper.INSTANCE::onlineDto2Vo);
    }

    /**
     * 强制下线指定会话
     */
    public void kickout(String tokenId) {
        sysMonitorService.kickout(tokenId);
    }
}
