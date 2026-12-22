package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.constant.RedisConstant;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.YesOrNo;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.mapper.BmOjProblemMapper;
import com.mini.pc.service.BmOjProblemService;
import com.mini.pojo.entity.pc.BmOjProblem;
import com.mini.pojo.mapper.pc.BmOjProblemStructMapper;
import com.mini.pojo.model.dto.pc.BmOjProblemDTO;
import com.mini.pojo.model.query.pc.BmOjProblemQuery;
import com.mini.pojo.model.vo.pc.BmOjProblemLabelVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 问题表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Service
@RequiredArgsConstructor
public class BmOjProblemServiceImpl extends ServiceImpl<BmOjProblemMapper, BmOjProblem> implements BmOjProblemService {

    private final BmOjProblemMapper bmOjProblemMapper;

    @Override
    public void add(BmOjProblemDTO bmOjProblemDTO) {
        BmOjProblem bmOjProblem = BmOjProblemStructMapper.INSTANCE.dto2Entity(bmOjProblemDTO);

        if (Objects.isNull(bmOjProblem.getId())) {
            bmOjProblem.setId(IDGenerator.next());
        }

        if (Objects.isNull(bmOjProblem.getProblemStatus())) {
            bmOjProblem.setProblemStatus(YesOrNo.YES);
        }

        // 生成唯一题目编号
        if (Objects.isNull(bmOjProblem.getProblemNo())) {
            String seqNoKey = RedisConstant.BM_PROBLEM_SEQ_NO;
            long seqNo = RedisUtils.incrAtomicValue(seqNoKey);
            bmOjProblem.setProblemNo(seqNo);
        }

        bmOjProblem.setProblemAcNum(0);
        bmOjProblem.setProblemSubNum(0);
        bmOjProblem.setDelFlag(Delete.NO);

        int b = bmOjProblemMapper.insert(bmOjProblem);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }
    }

    @Override
    public IPage<BmOjProblemLabelVo> selectPage(BmOjProblemQuery query) {
        return bmOjProblemMapper.page(query, query.build());
    }

    @Override
    public List<BmOjProblemLabelVo> selectByProblemIdList(List<Long> problemIdList) {
        return bmOjProblemMapper.selectByProblemIdList(problemIdList);
    }

    @Override
    public List<BmOjProblemDTO> selectByIdList(List<Long> problemIdList) {
        LambdaQueryWrapper<BmOjProblem> wrapper = Wrappers.lambdaQuery(BmOjProblem.class)
                .in(BmOjProblem::getId, problemIdList)
                .eq(BmOjProblem::getDelFlag, Delete.NO);
        return bmOjProblemMapper.selectList(wrapper)
                .stream()
                .map(BmOjProblemStructMapper.INSTANCE::entity2Dto)
                .collect(Collectors.toList());
    }

    @Override
    public BmOjProblemDTO selectById(Long problemId) {
        LambdaQueryWrapper<BmOjProblem> wrapper = Wrappers.lambdaQuery(BmOjProblem.class);
        wrapper.eq(BmOjProblem::getId, problemId)
                .eq(BmOjProblem::getDelFlag, Delete.NO)
                .last(LastSql.LIMIT_ONE);
        BmOjProblem bmOjProblem = bmOjProblemMapper.selectOne(wrapper);
        return BmOjProblemStructMapper.INSTANCE.entity2Dto(bmOjProblem);
    }

    @Override
    public void update(BmOjProblemDTO bmOjProblemDTO) {
        BmOjProblem bmOjProblem = BmOjProblemStructMapper.INSTANCE.dto2Entity(bmOjProblemDTO);
        int b = bmOjProblemMapper.updateById(bmOjProblem);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新失败");
        }
    }

    @Override
    public void del(Long problemId) {
        LambdaUpdateWrapper<BmOjProblem> wrapper = Wrappers.lambdaUpdate(BmOjProblem.class);
        wrapper.eq(BmOjProblem::getId, problemId)
                .set(BmOjProblem::getDelFlag, Delete.YES);
        int i = bmOjProblemMapper.update(wrapper);
        if (i <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    @Override
    public void batchSave(List<BmOjProblemDTO> bmOjProblemDTOList) {
        bmOjProblemDTOList.forEach(item -> {
            // 生成唯一题目编号
            if (Objects.isNull(item.getProblemNo())) {
                String seqNoKey = RedisConstant.BM_PROBLEM_SEQ_NO;
                long seqNo = RedisUtils.incrAtomicValue(seqNoKey);
                item.setProblemNo(seqNo);
            }
        });
        int i = bmOjProblemMapper.batchSave(bmOjProblemDTOList);
        if (i <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "批量保存失败");
        }
    }

    @Override
    public long selectMaxProblemNo() {
        LambdaQueryWrapper<BmOjProblem> wrapper = Wrappers.lambdaQuery(BmOjProblem.class)
                .select(BmOjProblem::getProblemNo)
                .orderByDesc(BmOjProblem::getProblemNo)
                .last(LastSql.LIMIT_ONE);

        BmOjProblem problem = bmOjProblemMapper.selectOne(wrapper);

        // 如果没有记录，返回0；否则返回最大的problemNo
        return problem != null ? problem.getProblemNo() : 0;
    }

    @Override
    public long selectProblemCount() {
        LambdaQueryWrapper<BmOjProblem> wrapper = Wrappers.lambdaQuery(BmOjProblem.class)
                .eq(BmOjProblem::getDelFlag, Delete.NO);
        return bmOjProblemMapper.selectCount(wrapper);
    }
}
