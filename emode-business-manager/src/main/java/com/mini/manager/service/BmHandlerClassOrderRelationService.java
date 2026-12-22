package com.mini.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.course.BmHandlerClass;
import com.mini.pojo.entity.course.BmHandlerClassOrderRelation;

/**
 * <p>
 * 待分班与课程订单关联表 服务类
 * </p>
 *
 * @author zhl
 * @since 2024-11-19
 */
public interface BmHandlerClassOrderRelationService extends IService<BmHandlerClassOrderRelation> {

    BmHandlerClass selectHandlerClassOrder(long orderId);
}
