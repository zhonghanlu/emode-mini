package com.mini.manager.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mini.pojo.entity.org.BmStudent;
import com.mini.pojo.model.dto.org.BmStudentDTO;
import com.mini.pojo.model.query.org.BmStudentQuery;
import com.mini.pojo.model.vo.operate.BmCourseStudentVo;
import com.mini.pojo.model.vo.org.BmStuClassTypeHourVo;
import com.mini.pojo.model.vo.org.BmStudentPatInfoVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 学生表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2024-11-15
 */
@Mapper
public interface BmStudentMapper extends BaseMapper<BmStudent> {

    IPage<BmStudentDTO> page(@Param("query") BmStudentQuery query, @Param("page") Page<BmStudentDTO> build);

    BmStudentPatInfoVo searchPatriarchInfo(@Param("stuId") Long id);

    BmStuClassTypeHourVo searchStuClassTypeHour(@Param("stuId") Long id);

    List<BmStudentDTO> relationClassHourData(@Param("stuIdList") Set<Long> stuIdList);

    List<BmCourseStudentVo> selectProportion();

}
