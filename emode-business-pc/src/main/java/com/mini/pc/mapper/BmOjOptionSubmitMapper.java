package com.mini.pc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mini.pojo.entity.pc.BmOjOptionSubmit;
import com.mini.pojo.model.dto.pc.BmOjSubmitPaperOptionDTO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 学生选择题提交记录表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-05-09
 */
public interface BmOjOptionSubmitMapper extends BaseMapper<BmOjOptionSubmit> {

    List<BmOjSubmitPaperOptionDTO> selectPaperOptionData(@Param("onlyRelationId") Long onlyRelationId, @Param("paperId") Long paperId, @Param("createTime") LocalDateTime createTime);
}
