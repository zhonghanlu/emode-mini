package com.emode.auth.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.auth.model.dto.AuthPermissionDTO;
import com.emode.auth.model.query.AuthPermissionQuery;

import java.util.List;

/**
 * @author zhl
 * @create 2024/6/3 15:43
 */
public interface IAuthPermissionService {

    /**
     * 新增权限信息
     */
    void insert(AuthPermissionDTO dto);

    /**
     * 删除权限信息
     */
    void del(long id);

    /**
     * 修改权限信息
     */
    void update(AuthPermissionDTO dto);

    /**
     * 权限分页
     */
    IPage<AuthPermissionDTO> pagePermission(AuthPermissionQuery authPermissionQuery);

    /**
     * 所有权限
     */
    List<AuthPermissionDTO> selectAll();

    /**
     * 查询详情
     */
    AuthPermissionDTO selectById(long id);

}
