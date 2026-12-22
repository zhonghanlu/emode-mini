package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.LastSql;
import com.mini.common.enums.number.Delete;
import com.mini.manager.mapper.BmHandlerClassMapper;
import com.mini.manager.mapper.BmHandlerClassOrderRelationMapper;
import com.mini.manager.service.BmHandlerClassOrderRelationService;
import com.mini.pojo.entity.course.BmHandlerClass;
import com.mini.pojo.entity.course.BmHandlerClassOrderRelation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * <p>
 * 待分班与课程订单关联表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2024-11-19
 */
@Service
@RequiredArgsConstructor
public class BmHandlerClassOrderRelationServiceImpl extends ServiceImpl<BmHandlerClassOrderRelationMapper, BmHandlerClassOrderRelation> implements BmHandlerClassOrderRelationService {

    private final BmHandlerClassOrderRelationMapper bmHandlerClassOrderRelationMapper;

    private final BmHandlerClassMapper bmHandlerClassMapper;

    @Override
    public BmHandlerClass selectHandlerClassOrder(long orderId) {
        LambdaQueryWrapper<BmHandlerClassOrderRelation> wrapper1 = Wrappers.lambdaQuery(BmHandlerClassOrderRelation.class);
        wrapper1.eq(BmHandlerClassOrderRelation::getCurOrderId, orderId)
                .eq(BmHandlerClassOrderRelation::getDelFlag, Delete.NO).last(LastSql.LIMIT_ONE);
        BmHandlerClassOrderRelation bmHandlerClassOrderRelation =
                bmHandlerClassOrderRelationMapper.selectOne(wrapper1);
        if (Objects.isNull(bmHandlerClassOrderRelation)) {
            return null;
        }
        return bmHandlerClassMapper.selectById(bmHandlerClassOrderRelation.getHandlerClassId());
    }
}
