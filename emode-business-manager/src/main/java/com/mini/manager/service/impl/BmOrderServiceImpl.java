package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.OrderStatus;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.mybatis.CommonMybatisUtil;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.manager.mapper.BmOrderMapper;
import com.mini.manager.service.BmOrderService;
import com.mini.pojo.entity.sale.BmOrder;
import com.mini.pojo.mapper.sale.BmOrderStructMapper;
import com.mini.pojo.model.dto.operate.BmCourseBuyDTO;
import com.mini.pojo.model.dto.sale.BmOrderDTO;
import com.mini.pojo.model.query.sale.BmOrderQuery;
import com.mini.pojo.model.vo.business.BmOrderVerifyDetailVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 订单表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2024-11-25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BmOrderServiceImpl extends ServiceImpl<BmOrderMapper, BmOrder> implements BmOrderService {

    private final BmOrderMapper bmOrderMapper;

    @Override
    public BmOrderDTO add(BmOrderDTO dto) {
        BmOrder bmOrder = BmOrderStructMapper.INSTANCE.dto2Entity(dto);

        // 初始化id
        if (Objects.isNull(bmOrder.getId())) {
            bmOrder.setId(IDGenerator.next());
        }

        bmOrder.setDelFlag(Delete.NO);

        // 初始化状态
        if (Objects.isNull(bmOrder.getOrderStatus())) {
            bmOrder.setOrderStatus(OrderStatus.TO_PAID);
        }

        int b = bmOrderMapper.insert(bmOrder);

        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }
        return BmOrderStructMapper.INSTANCE.entity2Dto(bmOrder);
    }

    @Override
    public void del(long id) {
        if (id <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "参数异常，id：" + id);
        }

        BmOrder bmOrder = CommonMybatisUtil.getById(id, bmOrderMapper);

        if (Objects.isNull(bmOrder)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前待删除数据不存在");
        }

        bmOrder.setDelFlag(Delete.YES);
        int b = bmOrderMapper.updateById(bmOrder);

        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    @Override
    public void update(BmOrderDTO dto) {
        // 校验数据是否存在
        boolean b = CommonMybatisUtil.isExistById(dto.getId(), bmOrderMapper);

        if (!b) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前待修改数据不存在");
        }

        BmOrder bmOrder = BmOrderStructMapper.INSTANCE.dto2Entity(dto);

        int b1 = bmOrderMapper.updateById(bmOrder);

        if (b1 <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新失败");
        }
    }

    @Override
    public BmOrderDTO selectById(long id) {
        return BmOrderStructMapper.INSTANCE.entity2Dto(CommonMybatisUtil.getById(id, bmOrderMapper));
    }

    @Override
    public IPage<BmOrderDTO> page(BmOrderQuery query) {
        return bmOrderMapper.page(query, query.build());
    }

    @Override
    public BmOrderVerifyDetailVo selectOrderVerifyDetail(Long orderId) {
        return bmOrderMapper.selectOrderVerifyDetail(orderId);
    }

    @Override
    public Integer selectDealAmount() {
        return bmOrderMapper.selectDealAmount();
    }

    @Override
    public List<BmCourseBuyDTO> selectBuyDataForDay(LocalDateTime startTime, LocalDateTime endTime) {
        return bmOrderMapper.selectBuyDataForDay(startTime, endTime);
    }

    @Override
    public List<BmOrderDTO> selectListByPayNoRefund(String payNo) {
        LambdaQueryWrapper<BmOrder> wrapper = Wrappers.lambdaQuery(BmOrder.class);
        wrapper.eq(BmOrder::getPayNo, payNo)
                // 若存在退款申请中，订单，不会到此处，会在第一步直接返回，所以此处直接查询退款成功订单
                .eq(BmOrder::getOrderStatus, OrderStatus.REFUNDED)
                .eq(BmOrder::getDelFlag, Delete.NO);
        return BmOrderStructMapper.INSTANCE.entityList2DtoList(bmOrderMapper.selectList(wrapper));
    }

    @Override
    public BmOrder getOrderIdByPayNo(String payNo) {
        LambdaQueryWrapper<BmOrder> wrapper = Wrappers.lambdaQuery(BmOrder.class);
        wrapper.eq(BmOrder::getPayNo, payNo)
                .in(BmOrder::getOrderStatus, OrderStatus.CONSUME_PAID, OrderStatus.HAVE_PAID)
                .eq(BmOrder::getDelFlag, Delete.NO)
                .last(LastSql.LIMIT_ONE);
        return bmOrderMapper.selectOne(wrapper);
    }

    @Override
    public BmOrderVerifyDetailVo selectPatchOrderVerifyDetail(Long orderId) {
        return bmOrderMapper.selectPatchOrderVerifyDetail(orderId);
    }

}
