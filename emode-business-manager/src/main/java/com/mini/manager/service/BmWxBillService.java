package com.mini.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.operate.BmWxBill;

import java.util.List;

/**
 * <p>
 * 微信方-交易账单数据-天统计 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-08-13
 */
public interface BmWxBillService extends IService<BmWxBill> {

    void batchSave(List<BmWxBill> bmWxBillList);

}
