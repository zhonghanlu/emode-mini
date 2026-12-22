package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.mapper.BmOjOperationMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.pc.service.BmOjOperationService;
import com.mini.pojo.entity.pc.BmOjOperation;
import com.mini.pojo.mapper.pc.BmOjOperationStructMapper;
import com.mini.pojo.model.dto.pc.BmOjOperationDTO;
import com.mini.pojo.model.vo.pc.BmOjOperationVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 编程题目详情 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
@Service
@RequiredArgsConstructor
public class BmOjOperationServiceImpl extends ServiceImpl<BmOjOperationMapper, BmOjOperation> implements BmOjOperationService {

    private final BmOjOperationMapper bmOjOperationMapper;

    @Override
    public void add(BmOjOperationDTO bmOjOperationDTO) {

        BmOjOperation bmOjOperation = BmOjOperationStructMapper.INSTANCE.dto2entity(bmOjOperationDTO);

        if (Objects.isNull(bmOjOperation.getId())) {
            bmOjOperation.setId(IDGenerator.next());
        }

        int b = bmOjOperationMapper.insert(bmOjOperation);

        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }

    }

    @Override
    public BmOjOperationVo selectByProblemId(Long problemId) {
        LambdaQueryWrapper<BmOjOperation> wrapper = Wrappers.lambdaQuery(BmOjOperation.class);
        wrapper.eq(BmOjOperation::getProblemId, problemId)
                .last(LastSql.LIMIT_ONE);
        BmOjOperation bmOjOperation = bmOjOperationMapper.selectOne(wrapper);
        return BmOjOperationStructMapper.INSTANCE.entity2Vo(bmOjOperation);
    }

    @Override
    public void update(BmOjOperationDTO bmOjOperationDTO) {
        BmOjOperation bmOjOperation = BmOjOperationStructMapper.INSTANCE.dto2entity(bmOjOperationDTO);

        if (Objects.isNull(bmOjOperation.getId())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "操作题详细信息id不能为空");
        }

        int b = bmOjOperationMapper.updateInfo(bmOjOperation);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新失败");
        }
    }

    @Override
    public void removeAllByProblemId(Long problemId) {
        LambdaQueryWrapper<BmOjOperation> wrapper = Wrappers.lambdaQuery(BmOjOperation.class);
        wrapper.eq(BmOjOperation::getProblemId, problemId);
        int b = bmOjOperationMapper.delete(wrapper);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    @Override
    public void batchSave(List<BmOjOperationDTO> bmOjOperationDTOList) {
        int i = bmOjOperationMapper.batchSave(bmOjOperationDTOList);
        if (i <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "批量保存失败");
        }
    }

    @Override
    public Map<Long, BmOjOperation> selectOperationByProblemIdList(List<Long> opertaionProblemIdList) {
        if (Objects.nonNull(opertaionProblemIdList) && !opertaionProblemIdList.isEmpty()) {
            LambdaQueryWrapper<BmOjOperation> wrapper = Wrappers.lambdaQuery(BmOjOperation.class);
            wrapper.in(BmOjOperation::getProblemId, opertaionProblemIdList);
            List<BmOjOperation> bmOjOperationList = bmOjOperationMapper.selectList(wrapper);
            return bmOjOperationList.stream()
                    .collect(Collectors.toMap(BmOjOperation::getProblemId, o -> o, (k1, k2) -> k1));
        }
        return Collections.emptyMap();
    }
}
