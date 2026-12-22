package com.mini.pc.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mini.pojo.entity.pc.BmOjProblem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mini.pojo.model.dto.pc.BmOjProblemDTO;
import com.mini.pojo.model.query.pc.BmOjProblemQuery;
import com.mini.pojo.model.vo.pc.BmOjProblemLabelVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 问题表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
public interface BmOjProblemMapper extends BaseMapper<BmOjProblem> {

    IPage<BmOjProblemLabelVo> page(@Param("query") BmOjProblemQuery query, Page<BmOjProblemDTO> build);

    List<BmOjProblemLabelVo> selectByProblemIdList(@Param("list") List<Long> problemIdList);

    int batchSave(@Param("list") List<BmOjProblemDTO> bmOjProblemDTOList);
}
