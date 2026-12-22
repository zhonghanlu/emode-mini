package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.number.Delete;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.mybatis.CommonMybatisUtil;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.mapper.BmOjProblemExplainMapper;
import com.mini.pc.service.BmOjProblemExplainService;
import com.mini.pojo.entity.pc.BmOjProblemExplain;
import com.mini.pojo.mapper.pc.BmOjProblemExplainStructMapper;
import com.mini.pojo.mapper.pc.BmOjProblemStructMapper;
import com.mini.pojo.model.dto.pc.BmOjProblemExplainDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 题解表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-06-17
 */
@Service
@RequiredArgsConstructor
public class BmOjProblemExplainServiceImpl extends ServiceImpl<BmOjProblemExplainMapper, BmOjProblemExplain> implements BmOjProblemExplainService {

    private final BmOjProblemExplainMapper bmOjProblemExplainMapper;

    @Override
    public void add(BmOjProblemExplainDTO dto) {
        BmOjProblemExplain bmOjProblemExplain = BmOjProblemExplainStructMapper.INSTANCE.dto2Entity(dto);

        if (Objects.isNull(bmOjProblemExplain.getId())) {
            bmOjProblemExplain.setId(IDGenerator.next());
        }

        bmOjProblemExplain.setDelFlag(Delete.NO);

        int b = bmOjProblemExplainMapper.insert(bmOjProblemExplain);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }
    }

    @Override
    public BmOjProblemExplainDTO selectById(Long id) {
        BmOjProblemExplain bmOjProblemExplain = CommonMybatisUtil.getById(id, bmOjProblemExplainMapper);
        return BmOjProblemExplainStructMapper.INSTANCE.entity2Dto(bmOjProblemExplain);
    }

    @Override
    public void update(BmOjProblemExplainDTO dto) {
        BmOjProblemExplain bmOjProblemExplain = BmOjProblemExplainStructMapper.INSTANCE.dto2Entity(dto);
        int b = bmOjProblemExplainMapper.updateById(bmOjProblemExplain);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新失败");
        }
    }

    @Override
    public void del(Long explainId) {
        LambdaUpdateWrapper<BmOjProblemExplain> updateWrapper = Wrappers.lambdaUpdate(BmOjProblemExplain.class);
        updateWrapper.eq(BmOjProblemExplain::getId, explainId)
                .set(BmOjProblemExplain::getDelFlag, Delete.YES);
        int b = bmOjProblemExplainMapper.update(updateWrapper);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除错误");
        }
    }

    @Override
    public List<BmOjProblemExplainDTO> selectByProblemId(Long problemId) {
        LambdaQueryWrapper<BmOjProblemExplain> wrapper = Wrappers.lambdaQuery(BmOjProblemExplain.class)
                .eq(BmOjProblemExplain::getExplainProblemId, problemId)
                .eq(BmOjProblemExplain::getDelFlag, Delete.NO);

        List<BmOjProblemExplain> bmOjProblemExplainList = bmOjProblemExplainMapper.selectList(wrapper);

        return BmOjProblemStructMapper.INSTANCE.entityList2DtoList(bmOjProblemExplainList);
    }
}
