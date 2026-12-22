package com.emode.plugin.ai.security;

import com.emode.common.utils.webmvc.Restful;
import com.emode.plugin.ai.security.IpBlackListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

/**
 * 安全管理
 *
 * @author zhl
 * @since 2025年8月29日11:08:50
 */
@Tag(name = "安全管理", description = "安全管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("/plugin/security")
public class SecurityAdminController {

    private final IpBlackListService ipBlackListService;

    /**
     * 获取黑名单列表
     */
    @Operation(summary = "获取黑名单列表")
    @GetMapping("/blacklist")
    public Restful<Set<String>> getBlackList() {
        return Restful.OBJECT(ipBlackListService.getBlackList()).build();
    }

    /**
     * 手动添加IP到黑名单
     */
    @Operation(summary = "手动添加IP到黑名单")
    @PostMapping("/blacklist/{ip}")
    public Restful<Void> addToBlackList(@PathVariable String ip) {
        ipBlackListService.manualAddToBlackList(ip);
        return Restful.SUCCESS().build();
    }

    /**
     * 手动从黑名单移除IP
     */
    @Operation(summary = "手动从黑名单移除IP")
    @DeleteMapping("/blacklist/{ip}")
    public Restful<Void> removeFromBlackList(@PathVariable String ip) {
        ipBlackListService.manualRemoveFromBlackList(ip);
        return Restful.SUCCESS().build();
    }
}
