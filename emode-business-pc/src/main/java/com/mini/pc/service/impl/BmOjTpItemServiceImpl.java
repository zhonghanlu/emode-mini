package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.pc.mapper.BmOjTpItemMapper;
import com.mini.pc.service.BmOjTpItemService;
import com.mini.pojo.entity.pc.BmOjTpItem;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 试卷从表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Service
@RequiredArgsConstructor
public class BmOjTpItemServiceImpl extends ServiceImpl<BmOjTpItemMapper, BmOjTpItem> implements BmOjTpItemService {

    private final BmOjTpItemMapper bmOjTpItemMapper;

    @Override
    public void batchSave(List<BmOjTpItem> bmOjTpItemList) {
        if (CollectionUtils.isNotEmpty(bmOjTpItemList)) {
            int b = bmOjTpItemMapper.batchSave(bmOjTpItemList);
            if (b == 0) {
                throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "试卷从表信息保存失败");
            }
        }
    }

    @Override
    public void delByPaperId(Long paperId) {
        LambdaUpdateWrapper<BmOjTpItem> wrapper = Wrappers.lambdaUpdate(BmOjTpItem.class);
        wrapper.eq(BmOjTpItem::getTpId, paperId);
        int b = bmOjTpItemMapper.delete(wrapper);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除试卷从表信息失败");
        }
    }

    @Override
    public void delByPaperIdAndProblemId(Long paperId, Long problemId) {
        LambdaQueryWrapper<BmOjTpItem> wrapper = Wrappers.lambdaQuery(BmOjTpItem.class);
        wrapper.eq(BmOjTpItem::getTpId, paperId);
        wrapper.eq(BmOjTpItem::getProblemId, problemId);
        int b = bmOjTpItemMapper.delete(wrapper);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除试卷从表信息失败");
        }
    }

    @Override
    public List<BmOjTpItem> selectByPaperId(Long paperId) {
        LambdaQueryWrapper<BmOjTpItem> wrapper = Wrappers.lambdaQuery(BmOjTpItem.class);
        wrapper.eq(BmOjTpItem::getTpId, paperId);
        return bmOjTpItemMapper.selectList(wrapper);
    }

    @Override
    public boolean selectProblemExistByPIdAndPId(Long paperId, Long problemId) {
        LambdaQueryWrapper<BmOjTpItem> wrapper = Wrappers.lambdaQuery(BmOjTpItem.class);
        wrapper.eq(BmOjTpItem::getTpId, paperId)
                .eq(BmOjTpItem::getProblemId, problemId);
        return bmOjTpItemMapper.selectCount(wrapper) > 0;
    }
}
