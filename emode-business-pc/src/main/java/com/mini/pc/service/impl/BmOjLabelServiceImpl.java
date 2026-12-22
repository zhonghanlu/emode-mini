package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.mapper.BmOjCategoryMapper;
import com.mini.pc.mapper.BmOjLabelMapper;
import com.mini.pc.service.BmOjLabelService;
import com.mini.pojo.entity.pc.BmOjCategory;
import com.mini.pojo.entity.pc.BmOjLabel;
import com.mini.pojo.mapper.pc.BmOjLabelStructMapper;
import com.mini.pojo.model.dto.pc.BmOjLabelDTO;
import com.mini.pojo.model.edit.pc.BmOjLabelEdit;
import com.mini.pojo.model.query.pc.BmOjLabelQuery;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 题目标签值 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
@Service
@RequiredArgsConstructor
public class BmOjLabelServiceImpl extends ServiceImpl<BmOjLabelMapper, BmOjLabel> implements BmOjLabelService {

    private final BmOjLabelMapper bmOjLabelMapper;

    private final BmOjCategoryMapper bmOjCategoryMapper;

    @Override
    public BmOjLabel selectById(Long problemLabelId) {
        LambdaQueryWrapper<BmOjLabel> wrapper = Wrappers.lambdaQuery(BmOjLabel.class);
        wrapper.eq(BmOjLabel::getId, problemLabelId)
                .last(LastSql.LIMIT_ONE);
        return bmOjLabelMapper.selectOne(wrapper);
    }

    @Override
    public List<BmOjLabel> selectByIdList(List<Long> problemLabelIdList) {
        if (CollectionUtils.isNotEmpty(problemLabelIdList)) {
            LambdaQueryWrapper<BmOjLabel> wrapper = Wrappers.lambdaQuery(BmOjLabel.class);
            wrapper.in(BmOjLabel::getId, problemLabelIdList);
            return bmOjLabelMapper.selectList(wrapper);
        }
        return Collections.emptyList();
    }

    @Override
    public IPage<BmOjLabelDTO> selectPage(BmOjLabelQuery query) {
        return bmOjLabelMapper.page(query, query.build());
    }

    @Override
    public void add(BmOjLabelDTO bmOjLabelDTO) {
        BmOjLabel bmOjLabel = BmOjLabelStructMapper.INSTANCE.dto2Entity(bmOjLabelDTO);

        // 基础校验
        LambdaQueryWrapper<BmOjLabel> wrapper = Wrappers.lambdaQuery(BmOjLabel.class);
        wrapper.eq(BmOjLabel::getLabelName, bmOjLabel.getLabelName())
                .last(LastSql.LIMIT_ONE);
        if (Objects.nonNull(bmOjLabelMapper.selectOne(wrapper))) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "标签已存在");
        }

        // 校验分类
        BmOjCategory bmOjCategory = getBmOjCategory(bmOjLabelDTO.getCategoryId());
        if (Objects.isNull(bmOjCategory)) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "分类不存在");
        }

        // 设置主键
        if (Objects.isNull(bmOjLabel.getId())) {
            bmOjLabel.setId(IDGenerator.next());
        }

        // 设置分类
        bmOjLabel.setCategoryId(bmOjCategory.getId());
        bmOjLabel.setCategoryName(bmOjCategory.getCategoryName());
        bmOjLabel.setCategoryAncestors(bmOjCategory.getAncestors() + "," + bmOjCategory.getId());

        int b = bmOjLabelMapper.insert(bmOjLabel);

        if (b != 1) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }
    }

    /**
     * 获取分类信息
     */
    private BmOjCategory getBmOjCategory(Long categoryId) {
        LambdaQueryWrapper<BmOjCategory> wrapper = Wrappers.lambdaQuery(BmOjCategory.class);
        wrapper.eq(BmOjCategory::getId, categoryId)
                .last(LastSql.LIMIT_ONE);

        return bmOjCategoryMapper.selectOne(wrapper);
    }

    @Override
    public void del(Long labelId) {
        getBmOjLabelDTO(labelId);

        int b = bmOjLabelMapper.deleteById(labelId);
        if (b != 1) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    @Override
    public void update(BmOjLabelEdit edit) {
        // 基础校验
        getBmOjLabelDTO(edit.getId());

        BmOjLabel bmOjLabel = BmOjLabelStructMapper.INSTANCE.edit2Entity(edit);

        // 校验分类
        BmOjCategory bmOjCategory = getBmOjCategory(edit.getCategoryId());
        if (Objects.isNull(bmOjCategory)) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "分类不存在");
        }

        // 设置分类
        bmOjLabel.setCategoryId(bmOjCategory.getId());
        bmOjLabel.setCategoryName(bmOjCategory.getCategoryName());
        bmOjLabel.setCategoryAncestors(bmOjCategory.getAncestors() + "," + bmOjCategory.getId());

        int b = bmOjLabelMapper.updateById(bmOjLabel);
        if (b != 1) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新失败");
        }

    }

    @Override
    public Map<Long, BmOjLabelDTO> selectMapByIdList(List<Long> labelIdList) {
        if (CollectionUtils.isNotEmpty(labelIdList)) {
            LambdaQueryWrapper<BmOjLabel> wrapper = Wrappers.lambdaQuery(BmOjLabel.class);
            wrapper.in(BmOjLabel::getId, labelIdList);
            return bmOjLabelMapper.selectList(wrapper)
                    .stream()
                    .map(BmOjLabelStructMapper.INSTANCE::entity2Dto)
                    .collect(Collectors.toMap(BmOjLabelDTO::getId, b -> b));
        }
        return Collections.emptyMap();
    }

    @Override
    public List<BmOjLabelDTO> labelList(Long categoryId) {
        LambdaQueryWrapper<BmOjLabel> wrapper = Wrappers.lambdaQuery(BmOjLabel.class);
        wrapper.eq(BmOjLabel::getCategoryId, categoryId)
                .or()
                .like(BmOjLabel::getCategoryAncestors, categoryId);
        return BmOjLabelStructMapper.INSTANCE.entityList2DtoList(bmOjLabelMapper.selectList(wrapper));
    }

    /**
     * 获取标签信息
     */
    private BmOjLabelDTO getBmOjLabelDTO(Long labelId) {
        BmOjLabel bmOjLabel = selectById(labelId);

        if (Objects.isNull(bmOjLabel)) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "标签不存在");
        }

        return BmOjLabelStructMapper.INSTANCE.entity2Dto(bmOjLabel);
    }
}
