package com.emode.base.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.base.model.dto.OnlineUserDTO;
import com.emode.base.model.dto.ServerMonitorDTO;
import com.emode.base.model.query.OnlineUserQuery;

/**
 * 系统监控服务
 *
 * @author zhl
 */
public interface ISysMonitorService {

    /**
     * 获取服务器与 JVM 监控信息
     */
    ServerMonitorDTO getServerInfo();

    /**
     * 在线用户分页查询
     */
    IPage<OnlineUserDTO> selectPage(OnlineUserQuery query);

    /**
     * 强制下线指定会话
     */
    void kickout(String tokenId);
}
