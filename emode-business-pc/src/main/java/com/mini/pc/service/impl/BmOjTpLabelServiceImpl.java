package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.mapper.BmOjTpLabelMapper;
import com.mini.pc.service.BmOjTpLabelService;
import com.mini.pojo.entity.pc.BmOjTpLabel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 试卷标签关系表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-05-19
 */
@Service
@RequiredArgsConstructor
public class BmOjTpLabelServiceImpl extends ServiceImpl<BmOjTpLabelMapper, BmOjTpLabel> implements BmOjTpLabelService {

    private final BmOjTpLabelMapper bmOjTpLabelMapper;

    @Override
    public void batchSave(List<BmOjTpLabel> bmOjTpLabelList) {
        bmOjTpLabelList.forEach(item -> {
            if (Objects.isNull(item.getId())) {
                item.setId(IDGenerator.next());
            }
        });

        int b = bmOjTpLabelMapper.batchSave(bmOjTpLabelList);

        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "批量新增失败");
        }
    }

    @Override
    public Map<Long, List<BmOjTpLabel>> selectByTpIdList(List<Long> tpIdList) {
        if (tpIdList.isEmpty()) {
            return Collections.emptyMap();
        }

        LambdaQueryWrapper<BmOjTpLabel> wrapper = Wrappers.lambdaQuery(BmOjTpLabel.class);
        wrapper.in(BmOjTpLabel::getTpId, tpIdList);
        return bmOjTpLabelMapper.selectList(wrapper)
                .stream()
                .collect(Collectors.groupingBy(BmOjTpLabel::getTpId));
    }

    @Override
    public void delByTpId(Long paperId) {
        LambdaQueryWrapper<BmOjTpLabel> wrapper = Wrappers.lambdaQuery(BmOjTpLabel.class);
        wrapper.eq(BmOjTpLabel::getTpId, paperId);

        int b = bmOjTpLabelMapper.delete(wrapper);

        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除试卷从表信息失败");
        }
    }
}
