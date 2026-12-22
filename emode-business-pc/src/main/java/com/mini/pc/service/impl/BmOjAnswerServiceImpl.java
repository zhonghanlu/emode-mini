package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.mapper.BmOjAnswerMapper;
import com.mini.pc.service.BmOjAnswerService;
import com.mini.pojo.entity.pc.BmOjAnswer;
import com.mini.pojo.mapper.pc.BmOjAnswerStructMapper;
import com.mini.pojo.model.dto.pc.BmOjAnswerDTO;
import com.mini.pojo.model.edit.pc.BmOjAnswerEdit;
import com.mini.pojo.model.request.pc.BmOjAnswerRequest;
import com.mini.pojo.model.vo.pc.BmOjAnswerDetailVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 单选、多选、判断答案表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
@Service
@RequiredArgsConstructor
public class BmOjAnswerServiceImpl extends ServiceImpl<BmOjAnswerMapper, BmOjAnswer> implements BmOjAnswerService {

    private final BmOjAnswerMapper bmOjAnswerMapper;

    @Override
    public void batchSave(List<BmOjAnswer> bmOjAnswerList) {
        if (CollectionUtils.isNotEmpty(bmOjAnswerList)) {
            int b = bmOjAnswerMapper.batchSave(bmOjAnswerList);
            if (b <= 0) {
                throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "答案信息保存失败");
            }
        }
    }

    @Override
    public List<BmOjAnswerDetailVo> selectByProblemId(Long problemId) {
        return bmOjAnswerMapper.selectByProblemId(problemId);
    }

    @Override
    public void remove(Long answerId) {
        BmOjAnswer bmOjAnswer = getBmOjAnswer(answerId);

        int b = bmOjAnswerMapper.deleteById(bmOjAnswer);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "答案信息删除失败");
        }
    }

    @Override
    public void update(BmOjAnswerEdit edit) {
        BmOjAnswer bmOjAnswer = getBmOjAnswer(edit.getId());

        bmOjAnswer.setProblemId(edit.getProblemId());
        bmOjAnswer.setAnswerVal(edit.getAnswerVal());
        bmOjAnswer.setAnswerOptionId(edit.getAnswerOptionId());
        int b = bmOjAnswerMapper.updateById(bmOjAnswer);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "答案信息更新失败");
        }
    }

    @Override
    public void add(BmOjAnswerRequest request) {
        BmOjAnswer bmOjAnswer = new BmOjAnswer();
        bmOjAnswer.setId(IDGenerator.next());
        bmOjAnswer.setProblemId(request.getProblemId());
        bmOjAnswer.setAnswerVal(request.getAnswerVal());
        bmOjAnswer.setAnswerOptionId(request.getAnswerOptionId());

        int b = bmOjAnswerMapper.insert(bmOjAnswer);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "答案信息保存失败");
        }
    }

    @Override
    public void removeAllByProblemId(Long problemId) {
        LambdaQueryWrapper<BmOjAnswer> wrapper = Wrappers.lambdaQuery(BmOjAnswer.class);
        wrapper.eq(BmOjAnswer::getProblemId, problemId);
        int b = bmOjAnswerMapper.delete(wrapper);
        if (b < 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    @Override
    public List<BmOjAnswerDTO> selectByProblemIdForDto(Long problemId) {
        LambdaQueryWrapper<BmOjAnswer> wrapper = Wrappers.lambdaQuery(BmOjAnswer.class);
        wrapper.eq(BmOjAnswer::getProblemId, problemId);
        List<BmOjAnswer> bmOjAnswerList = bmOjAnswerMapper.selectList(wrapper);
        return BmOjAnswerStructMapper.INSTANCE.entityList2DtoList(bmOjAnswerList);
    }

    @Override
    public List<BmOjAnswerDTO> selectByProblemIdList(List<Long> problemIdList) {
        LambdaQueryWrapper<BmOjAnswer> wrapper = Wrappers.lambdaQuery(BmOjAnswer.class);
        wrapper.in(BmOjAnswer::getProblemId, problemIdList);
        List<BmOjAnswer> bmOjAnswerList = bmOjAnswerMapper.selectList(wrapper);
        return BmOjAnswerStructMapper.INSTANCE.entityList2DtoList(bmOjAnswerList);
    }

    @Override
    public String selectByAnswerOptionIdList(List<Long> answerOptionIdList) {
        if (CollectionUtils.isNotEmpty(answerOptionIdList)) {
            LambdaQueryWrapper<BmOjAnswer> wrapper = Wrappers.lambdaQuery(BmOjAnswer.class);
            wrapper.in(BmOjAnswer::getAnswerOptionId, answerOptionIdList);
            List<BmOjAnswer> bmOjAnswerList = bmOjAnswerMapper.selectList(wrapper);
            if (CollectionUtils.isNotEmpty(bmOjAnswerList)) {
                StringBuilder sb = new StringBuilder();
                for (BmOjAnswer bmOjAnswer : bmOjAnswerList) {
                    sb.append(bmOjAnswer.getAnswerOptionId()).append(",");
                }
                return sb.substring(0, sb.length() - 1);
            }
        }
        return "";
    }

    @NotNull
    private BmOjAnswer getBmOjAnswer(Long answerId) {
        LambdaQueryWrapper<BmOjAnswer> wrapper = Wrappers.lambdaQuery(BmOjAnswer.class);
        wrapper.eq(BmOjAnswer::getId, answerId)
                .last(LastSql.LIMIT_ONE);
        BmOjAnswer bmOjAnswer = bmOjAnswerMapper.selectOne(wrapper);
        if (Objects.isNull(bmOjAnswer)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前答案不存在");
        }
        return bmOjAnswer;
    }
}
