package com.emode.base.mapperstruct;

import com.emode.base.model.dto.OnlineUserDTO;
import com.emode.base.model.dto.ServerMonitorDTO;
import com.emode.base.model.vo.OnlineUserVo;
import com.emode.base.model.vo.ServerMonitorVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 系统监控对象转换
 *
 * @author zhl
 */
@Mapper
public interface SysMonitorStructMapper {

    SysMonitorStructMapper INSTANCE = Mappers.getMapper(SysMonitorStructMapper.class);

    /**
     * 服务器监控信息 dto2vo
     */
    ServerMonitorVo serverDto2Vo(ServerMonitorDTO dto);

    /**
     * 在线用户 dto2vo
     */
    OnlineUserVo onlineDto2Vo(OnlineUserDTO dto);
}
