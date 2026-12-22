package com.mini.biz.manager.operate;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mini.common.enums.number.Delete;
import com.mini.manager.service.BmOrderService;
import com.mini.manager.service.BmWxBillService;
import com.mini.pojo.entity.operate.BmWxBill;
import com.mini.pojo.entity.sale.BmOrder;
import com.mini.pojo.mapper.operate.BmWxBillStructMapper;
import com.mini.pojo.mapper.sale.BmOrderStructMapper;
import com.mini.pojo.model.query.operate.BmBillQuery;
import com.mini.pojo.model.vo.operate.BmBillVo;
import com.mini.pojo.model.vo.operate.BmOrderBillVo;
import com.mini.pojo.model.vo.operate.BmWxBillVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zhl
 * @create 2025/8/12 15:37
 */
@Component
@RequiredArgsConstructor
public class BmBillBiz {

    private final BmOrderService bmOrderService;

    private final BmWxBillService bmWxBillService;

    /**
     * 总账数据展示
     *
     * @param query 查询条件
     * @return 总账数据
     */
    public BmBillVo display(BmBillQuery query) {
        BmBillVo bmBillVo = new BmBillVo();
        // 获取系统内总账数据
        LambdaQueryWrapper<BmOrder> query1 = Wrappers.lambdaQuery(BmOrder.class);
        query1.eq(BmOrder::getDelFlag, Delete.NO)
                .gt(BmOrder::getOrderCreateTime, query.getStartTime())
                .lt(BmOrder::getOrderCreateTime, query.getEndTime())
                .orderByDesc(BmOrder::getOrderCreateTime);
        List<BmOrder> bmOrderList = bmOrderService.list(query1);
        List<BmOrderBillVo> bmOrderBillVoList = BmOrderStructMapper.INSTANCE.entityList2BillVoList(bmOrderList);
        bmBillVo.setBmOrderBillVoList(bmOrderBillVoList);

        // 获取微信方订单数据
        LambdaQueryWrapper<BmWxBill> query2 = Wrappers.lambdaQuery(BmWxBill.class);
        query2.gt(BmWxBill::getTradeTime, query.getStartTime())
                .lt(BmWxBill::getTradeTime, query.getEndTime())
                .orderByDesc(BmWxBill::getTradeTime);
        List<BmWxBill> bmWxBillList = bmWxBillService.list(query2);
        List<BmWxBillVo> bmWxBillVoList = BmWxBillStructMapper.INSTANCE.entityList2WxBillVoList(bmWxBillList);
        bmBillVo.setBmWxBillVoList(bmWxBillVoList);
        return bmBillVo;
    }
}
