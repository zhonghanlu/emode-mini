package com.emode.auth.model.vo;

import com.emode.common.enums.str.MenuType;
import com.emode.common.utils.TreeNode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2024/7/4 16:40
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AuthPermissionVo extends TreeNode<AuthPermissionVo> {

    /**
     * 主键id
     */
    @Schema(title = "主键id")
    private Long id;

    /**
     * 父级id
     */
    @Schema(title = "父级id")
    private Long parentId;

    /**
     * 菜单名
     */
    @Schema(title = "菜单名")
    private String menuName;

    /**
     * 菜单path
     */
    @Schema(title = "菜单path")
    private String menuPath;

    /**
     * 菜单url
     */
    @Schema(title = "菜单url")
    private String menuUrl;

    /**
     * 授权(多个用逗号分隔，如：sys:user:list,sys:user:save)
     */
    @Schema(title = "授权(多个用逗号分隔，如：sys:user:list,sys:user:save)")
    private String permissions;

    /**
     * 按钮类型 按钮 菜单
     */
    @Schema(title = "类型：目录、按钮、菜单")
    private MenuType menuType;

    /**
     * 图标
     */
    @Schema(title = "图标")
    private String icon;

    /**
     * 排序
     */
    @Schema(title = "排序")
    private int sort;
}
