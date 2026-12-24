package com.emode.base.model.query;

import com.emode.common.enums.str.UserType;
import com.emode.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 在线用户查询
 *
 * @author zhl
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OnlineUserQuery extends PageQuery {

    /**
     * 用户名（模糊匹配）
     */
    @Parameter(description = "用户名")
    private String username;
    /**
     * 用户类型
     */
    @Parameter(description = "用户类型")
    private UserType userType;
}
