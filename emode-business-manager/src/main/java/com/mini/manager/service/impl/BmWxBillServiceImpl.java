package com.mini.manager.service.impl;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.manager.mapper.BmWxBillMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.manager.service.BmWxBillService;
import com.mini.pojo.entity.operate.BmWxBill;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 微信方-交易账单数据-天统计 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-08-13
 */
@Service
@RequiredArgsConstructor
public class BmWxBillServiceImpl extends ServiceImpl<BmWxBillMapper, BmWxBill> implements BmWxBillService {

    private final BmWxBillMapper bmWxBillMapper;

    @Override
    public void batchSave(List<BmWxBill> bmWxBillList) {
        int a = bmWxBillMapper.batchSave(bmWxBillList);
        if (a <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "交易账单数据保存失败");
        }
    }
}
