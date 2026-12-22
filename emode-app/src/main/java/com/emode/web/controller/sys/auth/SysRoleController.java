package com.emode.web.controller.sys.auth;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.auth.model.edit.AuthRoleRelationEdit;
import com.emode.auth.model.query.AuthRoleQuery;
import com.emode.auth.model.request.AuthRoleRelationRequest;
import com.emode.auth.model.vo.AuthRoleDetailVo;
import com.emode.auth.model.vo.AuthRoleVo;
import com.emode.biz.auth.SysRoleBiz;
import com.emode.common.annotation.OptLog;
import com.emode.common.utils.webmvc.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;


/**
 * @author zhl
 * @create 2024/6/4 17:04
 */
@Tag(name = "角色相关信息中心", description = "角色相关信息中心")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/sys-role")
public class SysRoleController {

    private final SysRoleBiz sysRoleBiz;

    @SaCheckPermission("system:role:query")
    @Operation(summary = "角色分页")
    @GetMapping("/page")
    public Restful<IPage<AuthRoleVo>> rolePage(@ParameterObject AuthRoleQuery query) {
        return Restful.OBJECT(sysRoleBiz.page(query)).build();
    }

    @Operation(summary = "所有角色")
    @GetMapping("/all")
    public Restful<List<AuthRoleVo>> all() {
        return Restful.OBJECT(sysRoleBiz.all()).build();
    }


    @Operation(summary = "角色详情")
    @GetMapping("/detail/{roleId}")
    public Restful<AuthRoleDetailVo> getRoleById(@PathVariable("roleId") Long id) {
        return Restful.OBJECT(sysRoleBiz.getRoleById(id)).build();
    }

    @OptLog
    @SaCheckPermission("system:role:add")
    @Operation(summary = "新增角色信息")
    @PostMapping("/add")
    public Restful<Void> insert(@RequestBody @Valid AuthRoleRelationRequest request) {
        sysRoleBiz.insert(request);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @SaCheckPermission("system:role:remove")
    @Operation(summary = "删除角色信息")
    @PostMapping("/del")
    public Restful<Void> del(Long id) {
        sysRoleBiz.del(id);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @SaCheckPermission("system:role:edit")
    @Operation(summary = "修改角色信息")
    @PostMapping("/update")
    public Restful<Void> update(@RequestBody @Valid AuthRoleRelationEdit edit) {
        sysRoleBiz.update(edit);
        return Restful.SUCCESS().build();
    }

}
