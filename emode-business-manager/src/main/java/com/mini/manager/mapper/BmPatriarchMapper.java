package com.mini.manager.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mini.pojo.entity.org.BmPatriarch;
import com.mini.pojo.model.dto.org.BmPatriarchDTO;
import com.mini.pojo.model.query.business.BmOrderProfileQuery;
import com.mini.pojo.model.query.org.BmPatriarchQuery;
import com.mini.pojo.model.vo.business.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 家长表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2024-11-15
 */
@Mapper
public interface BmPatriarchMapper extends BaseMapper<BmPatriarch> {

    IPage<BmPatriarchDTO> page(@Param("query") BmPatriarchQuery query, Page<BmPatriarchDTO> build);

    List<BmPatriarchStuInfoVo> selectMyChildInfo(Long patriarchId);

    List<BmPatriarchStuBaseInfo> patStuInfo(Long patriarchId);

    List<BmPatriarchStuProfileInfo> patProfileStuInfo(Long patriarchId);

    List<BmCourseProfileVo> courseProfileInfo(Long patriarchId);

    List<BmOrderProfileVo> orderProfileInfo(@Param("phone") String phone, @Param("query") BmOrderProfileQuery query, Page<BmOrderProfileVo> build);

    BmProfileInfoVo selectWxById(Long patriarchId);
}
