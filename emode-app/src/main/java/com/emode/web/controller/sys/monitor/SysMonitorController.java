package com.emode.web.controller.sys.monitor;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.base.model.query.OnlineUserQuery;
import com.emode.base.model.request.OnlineUserKickoutRequest;
import com.emode.base.model.vo.OnlineUserVo;
import com.emode.base.model.vo.ServerMonitorVo;
import com.emode.biz.base.SysMonitorBiz;
import com.emode.common.annotation.OptLog;
import com.emode.common.utils.webmvc.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 系统监控
 *
 * @author zhl
 */
@Tag(name = "系统监控", description = "系统监控")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/sys-monitor")
public class SysMonitorController {

    private final SysMonitorBiz sysMonitorBiz;

    @SaCheckPermission("system:monitor:query")
    @Operation(summary = "服务器监控信息")
    @GetMapping("/server")
    public Restful<ServerMonitorVo> serverInfo() {
        return Restful.OBJECT(sysMonitorBiz.serverInfo()).build();
    }

    @SaCheckPermission("system:monitor:query")
    @Operation(summary = "在线用户分页")
    @GetMapping("/online/page")
    public Restful<IPage<OnlineUserVo>> onlinePage(@ParameterObject OnlineUserQuery query) {
        return Restful.OBJECT(sysMonitorBiz.page(query)).build();
    }

    @OptLog
    @SaCheckPermission("system:monitor:kickout")
    @Operation(summary = "强制下线在线用户")
    @PostMapping("/online/kickout")
    public Restful<Void> kickout(@RequestBody @Valid OnlineUserKickoutRequest request) {
        sysMonitorBiz.kickout(request.getTokenId());
        return Restful.SUCCESS().build();
    }
}
