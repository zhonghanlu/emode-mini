package com.mini.manager.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.sale.BmOrder;
import com.mini.pojo.model.dto.operate.BmCourseBuyDTO;
import com.mini.pojo.model.dto.sale.BmOrderDTO;
import com.mini.pojo.model.query.sale.BmOrderQuery;
import com.mini.pojo.model.vo.business.BmOrderVerifyDetailVo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 订单表 服务类
 * </p>
 *
 * @author zhl
 * @since 2024-11-25
 */
public interface BmOrderService extends IService<BmOrder> {

    /**
     * 增
     */
    BmOrderDTO add(BmOrderDTO dto);

    /**
     * 删
     */
    void del(long id);

    /**
     * 改
     */
    void update(BmOrderDTO dto);

    /**
     * 查
     */
    BmOrderDTO selectById(long id);

    /**
     * 查分页
     */
    IPage<BmOrderDTO> page(BmOrderQuery query);

    /**
     * 核销详情
     */
    BmOrderVerifyDetailVo selectOrderVerifyDetail(Long orderId);

    /**
     * 订单支付总金额
     */
    Integer selectDealAmount();

    /**
     * 按照划分，每天每种类型课程购买数量
     */
    List<BmCourseBuyDTO> selectBuyDataForDay(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据支付号查询未退款的订单列表
     */
    List<BmOrderDTO> selectListByPayNoRefund(String payNo);

    /**
     * 根据支付号查询订单id
     */
    BmOrder getOrderIdByPayNo(String payNo);

    /**
     * 补单核销详情
     */
    BmOrderVerifyDetailVo selectPatchOrderVerifyDetail(Long orderId);
}
