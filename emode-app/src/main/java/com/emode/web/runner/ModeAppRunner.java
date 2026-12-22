package com.emode.web.runner;

import com.emode.base.service.ISysConfigService;
import com.emode.common.constant.RedisConstant;
import com.emode.common.utils.http.IPUtils;
import com.emode.common.utils.redis.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 启动后框架级缓存预热
 *
 * @author zhl
 */
@Slf4j
@Order(value = 0)
@Component
@RequiredArgsConstructor
public class ModeAppRunner implements ApplicationRunner {

    private final ISysConfigService sysConfigService;

    @Value("${server.port}")
    private String serverPort;

    @Override
    public void run(ApplicationArguments args) {
        log.info("openApi3接口地址 http://{}:{}/doc.html", IPUtils.getIp(), serverPort);

        log.info("全局token设置,添加在接口文档登录的AfterScript：{}", "\n" +
                "var code=ke.response.data.code;\n" +
                "if(code===200){\n" +
                "    //判断,如果服务端响应code是200才执行操作\n" +
                "    //获取token\n" +
                "    var token=ke.response.data.data.token;\n" +
                "    //1、如何参数是Header，则设置当前逻辑分组下的全局Header\n" +
                "    ke.global.setAllHeader(\"Authorization\",\"Bearer \" + token);\n" +
                "}\n");

        // 系统参数缓存
        Map<String, String> map = sysConfigService.selectAllForMap();
        if (CollectionUtils.isNotEmpty(map.keySet())) {
            map.keySet().forEach(key -> RedisUtils.setCacheObject(RedisConstant.SYS_CONFIG_KEY + key, map.get(key)));
        }
    }
}
