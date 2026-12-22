package com.mini.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mini.pojo.entity.org.BmStuClassHour;
import com.mini.pojo.model.query.operate.BmClassHourReportQuery;
import com.mini.pojo.model.vo.operate.BmClassHourReportDetailVo;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 学生与课时关系 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2024-12-12
 */
public interface BmStuClassHourMapper extends BaseMapper<BmStuClassHour> {

    int classHourCount();

    IPage<BmClassHourReportDetailVo> classHourPageForReport(@Param("query") BmClassHourReportQuery query, Page<BmClassHourReportDetailVo> build);
}
