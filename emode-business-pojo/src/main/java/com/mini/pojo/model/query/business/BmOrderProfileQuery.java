package com.mini.pojo.model.query.business;

import com.mini.common.enums.str.OrderStatus;
import com.mini.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/1 16:23
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BmOrderProfileQuery extends PageQuery {

    @Parameter(description = "订单状态")
    private OrderStatus orderStatus;

}
