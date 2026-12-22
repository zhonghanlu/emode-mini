package com.mini.pc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mini.pojo.entity.pc.BmOjSubmit;
import com.mini.pojo.model.dto.pc.*;
import com.mini.pojo.model.query.pc.BmOjRankingPaperQuery;
import com.mini.pojo.model.query.pc.BmOjSubmitHistoryQuery;
import com.mini.pojo.model.vo.pc.BmOjRankingPaperVo;
import com.mini.pojo.model.vo.pc.BmOjSubmitHistoryVo;
import com.mini.pojo.model.vo.pc.BmOjSubmitPaperHistoryVo;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 问题提交表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
public interface BmOjSubmitMapper extends BaseMapper<BmOjSubmit> {

    List<BmOjSubmitTimeDTO> selectBetweenYearTime(@Param("stuId") Long stuId, @Param("yearStartTime") LocalDateTime yearStartTime, @Param("yearEndTime") LocalDateTime yearEndTime);

    List<BmOjSubmitScoreDTO> selectScoreByRelationIdList(@Param("relationIdList") List<Long> relationIdList);

    List<BmOjSubmitCountDTO> selectBetweenYearCount(@Param("stuId") Long stuId, @Param("yearStartTime") LocalDateTime yearStartTime, @Param("yearEndTime") LocalDateTime yearEndTime);

    List<BmSubmitPerformanceDTO> selectPerformanceByRelationIdList(@Param("relationIdList") List<Long> onlyRelationIdList);

    IPage<BmOjRankingPaperVo> rankingPage(@Param("query") BmOjRankingPaperQuery query, Page<BmOjRankingPaperVo> build);

    IPage<BmOjSubmitHistoryVo> submitHistoryPage(@Param("query") BmOjSubmitHistoryQuery query, Page<BmOjSubmitHistoryVo> build);

    IPage<BmOjSubmitPaperHistoryVo> submitPaperHistoryPage(@Param("query") BmOjSubmitHistoryQuery query, Page<BmOjSubmitPaperHistoryVo> build);

    List<BmOjSubmitPaperDTO> selectPaperData(@Param("onlyRelationId") Long onlyRelationId, @Param("paperId") Long paperId, @Param("createTime") LocalDateTime createTime);

    List<BmOjSubmitFinishCountDTO> selectFinishCountByRelationIdList(@Param("stuId") Long studentId, @Param("relationIdList") List<Long> relationIdList);

    List<BmOJSubmitAnsweredDTO> selectSubmitIsAnswered(@Param("stuId") Long studentId, @Param("problemIdList") List<Long> problemIdList);
}
