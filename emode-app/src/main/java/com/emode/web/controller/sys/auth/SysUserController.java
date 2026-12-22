package com.emode.web.controller.sys.auth;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.auth.model.edit.AuthUserEdit;
import com.emode.auth.model.edit.AuthUserPasswordEdit;
import com.emode.auth.model.query.AuthUserQuery;
import com.emode.auth.model.request.AuthUserRequest;
import com.emode.auth.model.request.AuthUserRoleRequest;
import com.emode.auth.model.vo.AuthUserDetailVo;
import com.emode.auth.model.vo.AuthUserVo;
import com.emode.biz.auth.SysUserBiz;
import com.emode.common.annotation.OptLog;
import com.emode.common.enums.str.UserQueryType;
import com.emode.common.utils.webmvc.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * @author zhl
 * @create 2024/5/14 16:37
 */
@Tag(name = "用户相关信息中心", description = "用户相关信息中心")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/sys-user")
public class SysUserController {

    private final SysUserBiz sysUserBiz;

    @SaCheckPermission("system:user:query")
    @Operation(summary = "用户分页")
    @GetMapping("/page")
    public Restful<IPage<AuthUserVo>> page(@ParameterObject AuthUserQuery query) {
        return Restful.OBJECT(sysUserBiz.page(query)).build();
    }

    @OptLog
    @SaCheckPermission("system:user:add")
    @Operation(summary = "用户新增")
    @PostMapping("/add")
    public Restful<Void> add(@RequestBody @Valid AuthUserRequest request) {
        sysUserBiz.add(request);
        return Restful.SUCCESS().build();
    }

    @OptLog
//    @SaCheckPermission("system:user:edit") TODO :暂时去掉
    @Operation(summary = "用户修改")
    @PostMapping("/update")
    public Restful<Void> update(@RequestBody @Valid AuthUserEdit edit) {
        sysUserBiz.update(edit);
        return Restful.SUCCESS().build();
    }

    @OptLog
//    @Operation(summary = "修改用户密码") TODO :暂时去掉
    @PostMapping("/update-password")
    public Restful<Void> updatePassword(@RequestBody @Valid AuthUserPasswordEdit edit) {
        sysUserBiz.updatePassword(edit);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "用户角色关联")
    @PostMapping("/user-role-relation")
    public Restful<Void> relation(@RequestBody @Valid AuthUserRoleRequest request) {
        sysUserBiz.relationUserRole(request);
        return Restful.SUCCESS().build();
    }

    @Operation(summary = "用户详情")
    @GetMapping("/user-detail-type/{id}")
    public Restful<AuthUserDetailVo> getUserRolePermissionById(@PathVariable("id") Long id) {
        // 默认all，废弃接口，暂且使用下
        return Restful.OBJECT(sysUserBiz.getUserRolePermissionById(id, UserQueryType.ALL)).build();
    }

}


