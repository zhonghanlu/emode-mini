package com.mini.pc.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmOjSubmit;
import com.mini.pojo.model.dto.pc.*;
import com.mini.pojo.model.query.pc.BmOjRankingPaperQuery;
import com.mini.pojo.model.query.pc.BmOjSubmitCountQuery;
import com.mini.pojo.model.query.pc.BmOjSubmitHistoryQuery;
import com.mini.pojo.model.vo.pc.BmOjRankingPaperVo;
import com.mini.pojo.model.vo.pc.BmOjSubmitHistoryVo;
import com.mini.pojo.model.vo.pc.BmOjSubmitPaperHistoryVo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 问题提交表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
public interface BmOjSubmitService extends IService<BmOjSubmit> {

    BmOjSubmitDTO selectById(Long id);

    void updateById(BmOjSubmitDTO bmOjSubmitDTO);

    void add(BmOjSubmitDTO bmOjSubmitDTO);

    void update(BmOjSubmitDTO bmOjSubmitDTO);

    /**
     * 根据时间查询提交时间对应的状态信息
     */
    List<BmOjSubmitTimeDTO> selectBetweenYearTime(Long stuId, BmOjSubmitCountQuery query);

    /**
     * 根据时间查询提交次数信息
     */
    List<BmOjSubmitCountDTO> selectBetweenYearCount(Long stuId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据唯一关联id查询提交信息
     */
    List<BmSubmitPerformanceDTO> selectByOnlyRelationId(List<Long> onlyRelationIdList);

    /**
     * 排行榜
     */
    IPage<BmOjRankingPaperVo> rankingPage(BmOjRankingPaperQuery query);

    /**
     * 提交记录
     */
    IPage<BmOjSubmitHistoryVo> submitHistoryPage(BmOjSubmitHistoryQuery query);

    /**
     * 试卷提交记录
     */
    IPage<BmOjSubmitPaperHistoryVo> submitPaperHistoryPage(BmOjSubmitHistoryQuery query);

    /**
     * 试卷提交信息
     */
    List<BmOjSubmitPaperDTO> submitPaperData(Long onlyRelationId, Long paperId, LocalDateTime createTime);

    /**
     * 提交次数
     */
    long selectSubmitCount(Long studentId);

    /**
     * 提交通过率
     */
    long selectAcRate(Long studentId);

    /**
     * 提交是否已回答 key问题id val是否正确提交
     */
    Map<Long, Boolean> selectSubmitIsAnswered(Long studentId, List<Long> problemIdList);
}
