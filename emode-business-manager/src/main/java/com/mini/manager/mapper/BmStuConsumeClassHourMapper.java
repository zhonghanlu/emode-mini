package com.mini.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mini.pojo.entity.org.BmStuConsumeClassHour;
import com.mini.pojo.model.dto.org.BmStuConsumeClassHourDTO;
import com.mini.pojo.model.query.org.BmStuConsumeClassHourQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 学生课时消耗表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-05-14
 */
public interface BmStuConsumeClassHourMapper extends BaseMapper<BmStuConsumeClassHour> {

    IPage<BmStuConsumeClassHourDTO> page(@Param("query") BmStuConsumeClassHourQuery query, Page<BmStuConsumeClassHourDTO> build);

    boolean saveBatch(@Param("list") List<BmStuConsumeClassHour> bmStuConsumeClassHourList);

    int consumeClassHour();

}
