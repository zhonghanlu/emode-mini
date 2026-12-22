package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.pc.mapper.BmOjPLabelMapper;
import com.mini.pc.service.BmOjPLabelService;
import com.mini.pojo.entity.pc.BmOjPLabel;
import com.mini.pojo.model.vo.pc.BmOjLabelSimpleVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/21 10:32
 */
@Service
@RequiredArgsConstructor
public class BmOjPLabelServiceImpl extends ServiceImpl<BmOjPLabelMapper, BmOjPLabel> implements BmOjPLabelService {

    private final BmOjPLabelMapper bmOjPLabelMapper;

    @Override
    public void batchSave(List<BmOjPLabel> bmOjPLabelList) {
        int b = bmOjPLabelMapper.batchSave(bmOjPLabelList);
        if (b != bmOjPLabelList.size()) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "批量保存失败");
        }
    }

    @Override
    public void removeAllByProblemId(Long problemId) {
        LambdaQueryWrapper<BmOjPLabel> wrapper = Wrappers.lambdaQuery(BmOjPLabel.class);
        wrapper.eq(BmOjPLabel::getProblemId, problemId);
        int b = bmOjPLabelMapper.delete(wrapper);
        if (b < 0) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "删除失败");
        }
    }

    @Override
    public List<BmOjLabelSimpleVo> selectByProblemId(Long problemId) {
        return bmOjPLabelMapper.selectByProblemId(problemId);
    }
}
