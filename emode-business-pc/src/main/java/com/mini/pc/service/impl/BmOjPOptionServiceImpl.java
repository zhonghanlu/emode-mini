package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.mapper.BmOjPOptionMapper;
import com.mini.pc.service.BmOjPOptionService;
import com.mini.pojo.entity.pc.BmOjPOption;
import com.mini.pojo.model.edit.pc.BmOjPOptionEdit;
import com.mini.pojo.model.request.pc.BmOjOptionDetailRequest;
import com.mini.pojo.model.vo.pc.BmOjOptionDetailVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 单选、多选、判断选项表
 * 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Service
@RequiredArgsConstructor
public class BmOjPOptionServiceImpl extends ServiceImpl<BmOjPOptionMapper, BmOjPOption> implements BmOjPOptionService {

    private final BmOjPOptionMapper bmOjPOptionMapper;

    @Override
    public void batchSave(List<BmOjPOption> bmOjPOptionList) {
        if (CollectionUtils.isNotEmpty(bmOjPOptionList)) {
            int b = bmOjPOptionMapper.batchSave(bmOjPOptionList);
            if (b <= 0) {
                throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "选项信息保存失败");
            }
        }
    }

    @Override
    public List<BmOjOptionDetailVo> selectByProblemId(Long problemId) {
        return bmOjPOptionMapper.selectByProblemId(problemId);
    }

    @Override
    public void remove(Long optionId) {
        BmOjPOption bmOjPOption = getBmOjPOption(optionId);

        int b = bmOjPOptionMapper.deleteById(bmOjPOption);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }


    @Override
    public void update(BmOjPOptionEdit edit) {
        BmOjPOption bmOjPOption = getBmOjPOption(edit.getId());

        bmOjPOption.setProblemOption(edit.getProblemOption());
        bmOjPOption.setProblemOContent(edit.getProblemOContent());
        int b = bmOjPOptionMapper.updateById(bmOjPOption);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新失败");
        }
    }

    @Override
    public long add(BmOjOptionDetailRequest request) {
        BmOjPOption bmOjPOption = new BmOjPOption();
        bmOjPOption.setId(IDGenerator.next());
        bmOjPOption.setProblemId(request.getProblemId());
        bmOjPOption.setProblemOption(request.getProblemOption());
        bmOjPOption.setProblemOContent(request.getProblemOContent());

        int b = bmOjPOptionMapper.insert(bmOjPOption);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "添加失败");
        }
        return bmOjPOption.getId();
    }

    @Override
    public void removeAllByProblemId(Long problemId) {
        LambdaQueryWrapper<BmOjPOption> wrapper = Wrappers.lambdaQuery(BmOjPOption.class);
        wrapper.eq(BmOjPOption::getProblemId, problemId);
        int b = bmOjPOptionMapper.delete(wrapper);
        if (b < 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    @Override
    public Map<Long, BmOjPOption> selectBydIdListForMap(List<Long> optionIdList) {
        if (CollectionUtils.isNotEmpty(optionIdList)) {
            LambdaQueryWrapper<BmOjPOption> wrapper = Wrappers.lambdaQuery(BmOjPOption.class);
            wrapper.in(BmOjPOption::getId, optionIdList);
            List<BmOjPOption> bmOjPOptionList = bmOjPOptionMapper.selectList(wrapper);
            return bmOjPOptionList.stream().collect(Collectors.toMap(BmOjPOption::getId, option -> option));
        }
        return Collections.emptyMap();
    }

    @Override
    public BmOjPOption selectById(Long id) {
        return getBmOjPOption(id);
    }

    @Override
    public String selectByProblemIdAndOptionIdList(Long problemId, List<Long> inputList) {
        if (CollectionUtils.isNotEmpty(inputList)) {
            LambdaQueryWrapper<BmOjPOption> wrapper = Wrappers.lambdaQuery(BmOjPOption.class);
            wrapper.eq(BmOjPOption::getProblemId, problemId)
                    .in(BmOjPOption::getId, inputList);
            List<BmOjPOption> bmOjPOptionList = bmOjPOptionMapper.selectList(wrapper);
            if (CollectionUtils.isNotEmpty(bmOjPOptionList)) {
                return bmOjPOptionList.stream().map(BmOjPOption::getId)
                        .map(Object::toString)
                        .collect(Collectors.joining(","));
            }
        }
        return "";
    }

    @NotNull
    private BmOjPOption getBmOjPOption(Long optionId) {
        LambdaQueryWrapper<BmOjPOption> wrapper = Wrappers.lambdaQuery(BmOjPOption.class);
        wrapper.eq(BmOjPOption::getId, optionId)
                .last(LastSql.LIMIT_ONE);
        BmOjPOption bmOjPOption = bmOjPOptionMapper.selectOne(wrapper);
        if (Objects.isNull(bmOjPOption)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前选项不存在");
        }
        return bmOjPOption;
    }
}
