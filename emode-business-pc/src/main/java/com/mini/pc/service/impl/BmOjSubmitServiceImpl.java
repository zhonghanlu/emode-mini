package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.SubmitStatus;
import com.mini.common.enums.str.SubmitType;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.DecimalUtil;
import com.mini.common.utils.mybatis.CommonMybatisUtil;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.mapper.BmOjSubmitMapper;
import com.mini.pc.service.BmOjSubmitService;
import com.mini.pojo.entity.pc.BmOjSubmit;
import com.mini.pojo.mapper.pc.BmOjSubmitStructMapper;
import com.mini.pojo.model.dto.pc.*;
import com.mini.pojo.model.query.pc.BmOjRankingPaperQuery;
import com.mini.pojo.model.query.pc.BmOjSubmitCountQuery;
import com.mini.pojo.model.query.pc.BmOjSubmitHistoryQuery;
import com.mini.pojo.model.vo.pc.BmOjRankingPaperVo;
import com.mini.pojo.model.vo.pc.BmOjSubmitHistoryVo;
import com.mini.pojo.model.vo.pc.BmOjSubmitPaperHistoryVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 问题提交表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Service
@RequiredArgsConstructor
public class BmOjSubmitServiceImpl extends ServiceImpl<BmOjSubmitMapper, BmOjSubmit> implements BmOjSubmitService {

    private final BmOjSubmitMapper bmOjSubmitMapper;

    @Override
    public void add(BmOjSubmitDTO bmOjSubmitDTO) {
        BmOjSubmit bmOjSubmit = BmOjSubmitStructMapper.INSTANCE.dto2Entity(bmOjSubmitDTO);

        if (Objects.isNull(bmOjSubmit.getId())) {
            bmOjSubmit.setId(IDGenerator.next());
        }

        if (Objects.isNull(bmOjSubmit.getPaperId())) {
            bmOjSubmit.setPaperId(0L);
        }

        bmOjSubmit.setDelFlag(Delete.NO);

        int i = bmOjSubmitMapper.insert(bmOjSubmit);
        if (i <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "添加提交信息失败");
        }
    }

    @Override
    public void update(BmOjSubmitDTO bmOjSubmitDTO) {
        BmOjSubmit bmOjSubmit = BmOjSubmitStructMapper.INSTANCE.dto2Entity(bmOjSubmitDTO);
        int i = bmOjSubmitMapper.updateById(bmOjSubmit);
        if (i <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新提交信息失败");
        }
    }

    @Override
    public List<BmOjSubmitTimeDTO> selectBetweenYearTime(Long stuId, BmOjSubmitCountQuery query) {
        return bmOjSubmitMapper.selectBetweenYearTime(stuId, query.getYearStartTime(), query.getYearEndTime());
    }

    @Override
    public List<BmOjSubmitCountDTO> selectBetweenYearCount(Long stuId, LocalDateTime startTime, LocalDateTime endTime) {
        return bmOjSubmitMapper.selectBetweenYearCount(stuId, startTime, endTime);
    }

    @Override
    public List<BmSubmitPerformanceDTO> selectByOnlyRelationId(List<Long> onlyRelationIdList) {
        return bmOjSubmitMapper.selectPerformanceByRelationIdList(onlyRelationIdList);
    }

    @Override
    public IPage<BmOjRankingPaperVo> rankingPage(BmOjRankingPaperQuery query) {
        return bmOjSubmitMapper.rankingPage(query, query.build());
    }

    @Override
    public IPage<BmOjSubmitHistoryVo> submitHistoryPage(BmOjSubmitHistoryQuery query) {
        return bmOjSubmitMapper.submitHistoryPage(query, query.build());
    }

    @Override
    public IPage<BmOjSubmitPaperHistoryVo> submitPaperHistoryPage(BmOjSubmitHistoryQuery query) {
        return bmOjSubmitMapper.submitPaperHistoryPage(query, query.build());
    }

    @Override
    public List<BmOjSubmitPaperDTO> submitPaperData(Long onlyRelationId, Long paperId, LocalDateTime createTime) {
        return bmOjSubmitMapper.selectPaperData(onlyRelationId, paperId, createTime);
    }

    @Override
    public long selectSubmitCount(Long studentId) {
        LambdaQueryWrapper<BmOjSubmit> wrapper = Wrappers.lambdaQuery(BmOjSubmit.class);
        wrapper.eq(BmOjSubmit::getStuId, studentId)
                .eq(BmOjSubmit::getDelFlag, Delete.NO);
        return bmOjSubmitMapper.selectCount(wrapper);
    }

    @Override
    public long selectAcRate(Long studentId) {
        LambdaQueryWrapper<BmOjSubmit> wrapper = Wrappers.lambdaQuery(BmOjSubmit.class);
        wrapper.eq(BmOjSubmit::getStuId, studentId)
                .eq(BmOjSubmit::getSubmitType, SubmitType.SIMPLE)
                .eq(BmOjSubmit::getStatus, SubmitStatus.STATUS_ACCEPTED)
                .eq(BmOjSubmit::getDelFlag, Delete.NO);

        long acCount = bmOjSubmitMapper.selectCount(wrapper);

        LambdaQueryWrapper<BmOjSubmit> wrapper1 = Wrappers.lambdaQuery(BmOjSubmit.class);
        wrapper1.eq(BmOjSubmit::getStuId, studentId)
                .eq(BmOjSubmit::getSubmitType, SubmitType.SIMPLE)
                .eq(BmOjSubmit::getDelFlag, Delete.NO);
        long wCount = bmOjSubmitMapper.selectCount(wrapper1);

        double acRate = DecimalUtil.div(acCount, wCount, 2);
        return BigDecimal.valueOf(acRate * 100).longValue();
    }

    @Override
    public Map<Long, Boolean> selectSubmitIsAnswered(Long studentId, List<Long> problemIdList) {
        if (problemIdList.isEmpty()) {
            return Collections.emptyMap();
        }
        List<BmOJSubmitAnsweredDTO> bmOJSubmitAnsweredDTOList = bmOjSubmitMapper.selectSubmitIsAnswered(studentId, problemIdList);
        if (!bmOJSubmitAnsweredDTOList.isEmpty()) {
            return bmOJSubmitAnsweredDTOList.stream()
                    // sql 已经聚合了 可以直接toMap
                    .collect(Collectors.toMap(BmOJSubmitAnsweredDTO::getProblemId, BmOJSubmitAnsweredDTO::getIsAnswered));
        }
        return Collections.emptyMap();
    }

    @Override
    public BmOjSubmitDTO selectById(Long id) {
        BmOjSubmit bmOjSubmit = CommonMybatisUtil.getById(id, bmOjSubmitMapper);
        return BmOjSubmitStructMapper.INSTANCE.entity2Dto(bmOjSubmit);
    }

    @Override
    public void updateById(BmOjSubmitDTO bmOjSubmitDTO) {
        BmOjSubmit bmOjSubmit = CommonMybatisUtil.getById(bmOjSubmitDTO.getId(), bmOjSubmitMapper);

        if (Objects.isNull(bmOjSubmit)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前提交信息不存在");
        }

        bmOjSubmit = BmOjSubmitStructMapper.INSTANCE.dto2Entity(bmOjSubmitDTO);

        int i = bmOjSubmitMapper.updateById(bmOjSubmit);
        if (i <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新提交信息失败");
        }
    }
}
