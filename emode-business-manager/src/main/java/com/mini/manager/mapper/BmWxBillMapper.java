package com.mini.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mini.pojo.entity.operate.BmWxBill;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 微信方-交易账单数据-天统计 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-08-13
 */
public interface BmWxBillMapper extends BaseMapper<BmWxBill> {

    int batchSave(@Param("list") List<BmWxBill> bmWxBillList);
}
