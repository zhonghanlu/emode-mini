package com.emode.core.satoken;

import com.emode.common.enums.str.UserType;
import com.emode.common.model.LoginUser;
import com.emode.common.utils.LoginUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockStatic;

/**
 * Sa-Token 权限接口实现测试
 */
class SaPermissionImplTest {

    private SaPermissionImpl saPermission;

    private MockedStatic<LoginUtils> loginUtilsMock;

    @BeforeEach
    void setUp() {
        saPermission = new SaPermissionImpl();
        loginUtilsMock = mockStatic(LoginUtils.class);
    }

    @AfterEach
    void tearDown() {
        loginUtilsMock.close();
    }

    @Test
    @DisplayName("管理端用户返回会话中的菜单与角色权限")
    void shouldReturnPermissionsAndRolesForManager() {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserType(UserType.MANAGER);
        loginUser.setMenuPermission(new LinkedHashSet<>(Arrays.asList("*:*:*", "system:user:list")));
        loginUser.setRolePermission(new LinkedHashSet<>(Collections.singletonList("superAdmin")));
        loginUtilsMock.when(LoginUtils::getLoginUser).thenReturn(loginUser);

        assertThat(saPermission.getPermissionList(1L, "login")).containsExactly("*:*:*", "system:user:list");
        assertThat(saPermission.getRoleList(1L, "login")).containsExactly("superAdmin");
    }

    @Test
    @DisplayName("非管理端暂不返回权限与角色")
    void shouldReturnEmptyForPcUser() {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserType(UserType.PC);
        loginUser.setMenuPermission(new LinkedHashSet<>(Collections.singletonList("system:user:list")));
        loginUser.setRolePermission(new LinkedHashSet<>(Collections.singletonList("normal")));
        loginUtilsMock.when(LoginUtils::getLoginUser).thenReturn(loginUser);

        assertThat(saPermission.getPermissionList(2L, "login")).isEmpty();
        assertThat(saPermission.getRoleList(2L, "login")).isEmpty();
    }
}
