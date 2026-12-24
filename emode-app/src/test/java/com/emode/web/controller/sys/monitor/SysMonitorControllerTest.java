package com.emode.web.controller.sys.monitor;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.emode.base.model.query.OnlineUserQuery;
import com.emode.base.model.request.OnlineUserKickoutRequest;
import com.emode.base.model.vo.OnlineUserVo;
import com.emode.base.model.vo.ServerMonitorVo;
import com.emode.biz.base.SysMonitorBiz;
import com.emode.common.utils.webmvc.Restful;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 系统监控接口测试
 */
@ExtendWith(MockitoExtension.class)
class SysMonitorControllerTest {

    @Mock
    private SysMonitorBiz sysMonitorBiz;

    private SysMonitorController sysMonitorController;

    @BeforeEach
    void setUp() {
        sysMonitorController = new SysMonitorController(sysMonitorBiz);
    }

    @Test
    @DisplayName("服务器监控接口返回业务层监控信息")
    void serverInfoShouldReturnMonitorInfo() {
        ServerMonitorVo vo = new ServerMonitorVo();
        vo.setHostName("emode-host");
        when(sysMonitorBiz.serverInfo()).thenReturn(vo);

        Restful<ServerMonitorVo> result = sysMonitorController.serverInfo();

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getObject()).isSameAs(vo);
    }

    @Test
    @DisplayName("在线用户分页接口返回业务层分页数据")
    void onlinePageShouldReturnPage() {
        OnlineUserVo vo = new OnlineUserVo();
        vo.setTokenId("token-1");
        vo.setUsername("admin");
        Page<OnlineUserVo> page = new Page<>(1, 10);
        page.setTotal(1);
        page.setRecords(Collections.singletonList(vo));
        OnlineUserQuery query = new OnlineUserQuery();
        query.setPageNum(1);
        query.setPageSize(10);
        when(sysMonitorBiz.page(query)).thenReturn(page);

        Restful<IPage<OnlineUserVo>> result = sysMonitorController.onlinePage(query);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getObject().getTotal()).isEqualTo(1);
        assertThat(result.getObject().getRecords()).containsExactly(vo);
    }

    @Test
    @DisplayName("强制下线接口委托业务层并返回成功")
    void kickoutShouldDelegateToBiz() {
        OnlineUserKickoutRequest request = new OnlineUserKickoutRequest();
        request.setTokenId("token-1");

        Restful<Void> result = sysMonitorController.kickout(request);

        assertThat(result.getCode()).isEqualTo(200);
        verify(sysMonitorBiz).kickout("token-1");
    }
}
