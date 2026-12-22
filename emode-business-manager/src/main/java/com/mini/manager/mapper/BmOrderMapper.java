package com.mini.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mini.pojo.entity.sale.BmOrder;
import com.mini.pojo.model.dto.operate.BmCourseBuyDTO;
import com.mini.pojo.model.dto.sale.BmOrderDTO;
import com.mini.pojo.model.query.sale.BmOrderQuery;
import com.mini.pojo.model.vo.business.BmOrderVerifyDetailVo;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 订单表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2024-11-25
 */
public interface BmOrderMapper extends BaseMapper<BmOrder> {

    IPage<BmOrderDTO> page(@Param("query") BmOrderQuery query, Page<BmOrderDTO> build);

    BmOrderVerifyDetailVo selectOrderVerifyDetail(Long orderId);

    BmOrderVerifyDetailVo selectPatchOrderVerifyDetail(Long orderId);

    Integer selectDealAmount();

    List<BmCourseBuyDTO> selectBuyDataForDay(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}
