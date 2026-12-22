package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.mapper.BmOjCaseMapper;
import com.mini.pc.service.BmOjCaseService;
import com.mini.pojo.entity.pc.BmOjCase;
import com.mini.pojo.mapper.pc.BmOjCaseStructMapper;
import com.mini.pojo.model.dto.pc.BmOjCaseDTO;
import com.mini.pojo.model.edit.pc.BmOjCaseEdit;
import com.mini.pojo.model.request.pc.BmOjCaseDetailRequest;
import com.mini.pojo.model.vo.pc.BmOjCaseDetailVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 测试用例表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Service
@RequiredArgsConstructor
public class BmOjCaseServiceImpl extends ServiceImpl<BmOjCaseMapper, BmOjCase> implements BmOjCaseService {

    private final BmOjCaseMapper bmOjCaseMapper;

    @Override
    public void batchSave(List<BmOjCase> bmOjCaseList) {
        if (CollectionUtils.isNotEmpty(bmOjCaseList)) {
            int b = bmOjCaseMapper.batchSave(bmOjCaseList);
            if (b <= 0) {
                throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "测试用例保存失败");
            }
        }
    }

    @Override
    public List<BmOjCaseDetailVo> selectByProblemIdLimit3(Long problemId) {
        LambdaQueryWrapper<BmOjCase> wrapper = Wrappers.lambdaQuery(BmOjCase.class);
        wrapper.eq(BmOjCase::getProblemId, problemId)
                .last(LastSql.LIMIT_THREE);
        List<BmOjCase> bmOjCaseList = bmOjCaseMapper.selectList(wrapper);
        return BmOjCaseStructMapper.INSTANCE.entity2DetailVo(bmOjCaseList);
    }

    @Override
    public List<BmOjCaseDetailVo> selectByProblemId(Long problemId) {
        LambdaQueryWrapper<BmOjCase> wrapper = Wrappers.lambdaQuery(BmOjCase.class);
        wrapper.eq(BmOjCase::getProblemId, problemId);
        List<BmOjCase> bmOjCaseList = bmOjCaseMapper.selectList(wrapper);
        return BmOjCaseStructMapper.INSTANCE.entity2DetailVo(bmOjCaseList);
    }

    @Override
    public List<BmOjCaseDTO> selectByProblemIdForDto(Long problemId) {
        LambdaQueryWrapper<BmOjCase> wrapper = Wrappers.lambdaQuery(BmOjCase.class);
        wrapper.eq(BmOjCase::getProblemId, problemId);
        List<BmOjCase> bmOjCaseList = bmOjCaseMapper.selectList(wrapper);
        return BmOjCaseStructMapper.INSTANCE.entityList2DtoList(bmOjCaseList);
    }

    @Override
    public void update(BmOjCaseEdit edit) {
        BmOjCase bmOjCase = getBmOjCase(edit.getId());

        bmOjCase.setInputCase(edit.getInputCase());
        bmOjCase.setOutputCase(edit.getOutputCase());
        int b = bmOjCaseMapper.updateById(bmOjCase);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "测试用例更新失败");
        }
    }

    @Override
    public void add(BmOjCaseDetailRequest request) {
        BmOjCase bmOjCase = new BmOjCase();
        bmOjCase.setId(IDGenerator.next());
        bmOjCase.setProblemId(request.getProblemId());
        bmOjCase.setInputCase(request.getInputCase());
        bmOjCase.setOutputCase(request.getOutputCase());

        int b = bmOjCaseMapper.insert(bmOjCase);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "测试用例保存失败");
        }
    }

    @Override
    public void remove(Long caseId) {
        BmOjCase bmOjCase = getBmOjCase(caseId);

        int b = bmOjCaseMapper.deleteById(bmOjCase);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "测试用例删除失败");
        }
    }

    @Override
    public void removeAllByProblemId(Long problemId) {
        LambdaQueryWrapper<BmOjCase> wrapper = Wrappers.lambdaQuery(BmOjCase.class);
        wrapper.eq(BmOjCase::getProblemId, problemId);
        int b = bmOjCaseMapper.delete(wrapper);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }


    @NotNull
    private BmOjCase getBmOjCase(Long caseId) {
        LambdaQueryWrapper<BmOjCase> wrapper = Wrappers.lambdaQuery(BmOjCase.class);
        wrapper.eq(BmOjCase::getId, caseId);
        BmOjCase bmOjCase = bmOjCaseMapper.selectOne(wrapper);
        if (Objects.isNull(bmOjCase)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前测试用例不存在");
        }
        return bmOjCase;
    }
}
