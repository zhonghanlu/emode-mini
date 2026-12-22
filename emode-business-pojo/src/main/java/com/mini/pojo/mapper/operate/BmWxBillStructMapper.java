package com.mini.pojo.mapper.operate;

import com.mini.pojo.entity.operate.BmWxBill;
import com.mini.pojo.model.vo.operate.BmWxBillVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zhl
 * @create 2025/8/13 16:36
 */
@Mapper
public interface BmWxBillStructMapper {

    BmWxBillStructMapper INSTANCE = Mappers.getMapper(BmWxBillStructMapper.class);

    /**
     * entityList2WxBillVoList
     *
     * @param entityList entityList
     * @return List<BmWxBillVo>
     */
    List<BmWxBillVo> entityList2WxBillVoList(List<BmWxBill> entityList);
}
