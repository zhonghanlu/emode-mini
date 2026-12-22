package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.mapper.BmOjCategoryMapper;
import com.mini.pc.mapper.BmOjLabelMapper;
import com.mini.pc.service.BmOjCategoryService;
import com.mini.pojo.entity.pc.BmOjCategory;
import com.mini.pojo.entity.pc.BmOjLabel;
import com.mini.pojo.mapper.pc.BmOjCategoryStructMapper;
import com.mini.pojo.model.dto.pc.BmOjCategoryDTO;
import com.mini.pojo.model.edit.pc.BmOjCategoryEdit;
import com.mini.pojo.model.query.pc.BmOjCategoryQuery;
import com.mini.pojo.model.vo.pc.BmOjCategoryVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 题目的分类标签 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
@Service
@RequiredArgsConstructor
public class BmOjCategoryServiceImpl extends ServiceImpl<BmOjCategoryMapper, BmOjCategory> implements BmOjCategoryService {

    private final BmOjCategoryMapper bmOjCategoryMapper;

    private final BmOjLabelMapper bmOjLabelMapper;

    @Override
    public BmOjCategory selectById(Long problemCategoryId) {
        LambdaQueryWrapper<BmOjCategory> wrapper = Wrappers.lambdaQuery(BmOjCategory.class);
        wrapper.eq(BmOjCategory::getId, problemCategoryId)
                .last(LastSql.LIMIT_ONE);
        return bmOjCategoryMapper.selectOne(wrapper);
    }

    @Override
    public void add(BmOjCategoryDTO bmOjCategoryDTO) {
        BmOjCategory bmOjCategory = BmOjCategoryStructMapper.INSTANCE.dto2Entity(bmOjCategoryDTO);

        LambdaQueryWrapper<BmOjCategory> wrapper = Wrappers.lambdaQuery(BmOjCategory.class);
        wrapper.eq(BmOjCategory::getCategoryName, bmOjCategoryDTO.getCategoryName())
                .eq(BmOjCategory::getParentId, bmOjCategoryDTO.getParentId())
                .last(LastSql.LIMIT_ONE);
        if (Objects.nonNull(bmOjCategoryMapper.selectOne(wrapper))) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "分类已存在");
        }

        if (Objects.isNull(bmOjCategory.getId())) {
            bmOjCategory.setId(IDGenerator.next());
        }

        // 非顶级节点
        String ancestors = "0";
        if (bmOjCategory.getParentId() != 0) {
            BmOjCategory parentNode = selectById(bmOjCategory.getParentId());
            ancestors = parentNode.getAncestors() + "," + parentNode.getId();
        }
        bmOjCategory.setAncestors(ancestors);

        int b = bmOjCategoryMapper.insert(bmOjCategory);

        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }
    }

    @Override
    public IPage<BmOjCategoryDTO> selectPage(BmOjCategoryQuery query) {
        IPage<BmOjCategoryDTO> page = query.build();
        IPage<BmOjCategoryDTO> bmOjCategoryDTOIPage = bmOjCategoryMapper.page(query, query.build());

        List<BmOjCategoryDTO> records = bmOjCategoryDTOIPage.getRecords();
        List<BmOjCategoryDTO> bmOjCategoryDTOList = getTree(records, records);

        page.setTotal(bmOjCategoryDTOIPage.getTotal());
        return page.setRecords(bmOjCategoryDTOList);
    }

    /**
     * 递归获取树结构
     */
    private List<BmOjCategoryDTO> getTree(List<BmOjCategoryDTO> records, List<BmOjCategoryDTO> valList) {
        List<Long> idList = records.stream().map(BmOjCategoryDTO::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(idList)) {
            LambdaQueryWrapper<BmOjCategory> queryWrapper = Wrappers.lambdaQuery(BmOjCategory.class);
            queryWrapper.in(BmOjCategory::getParentId, idList);
            List<BmOjCategory> bmOjCategoryList = bmOjCategoryMapper.selectList(queryWrapper);
            List<BmOjCategoryDTO> bmOjCategoryDTOList = BmOjCategoryStructMapper.INSTANCE.entityList2DtoList(bmOjCategoryList);
            // 将子节点添加到当前层级的节点列表中
            valList.addAll(bmOjCategoryDTOList);

            // 递归处理子节点
            getTree(bmOjCategoryDTOList, valList);
        }
        return valList;
    }

    @Override
    public void del(Long categoryId) {
        BmOjCategory bmOjCategory = selectById(categoryId);
        if (Objects.isNull(bmOjCategory)) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "分类不存在");
        }

        // 校验是否有子类
        if (!getChildren(categoryId).isEmpty()) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "该分类下有子分类，请先删除子分类");
        }

        // 校验是否有关联标签
        LambdaQueryWrapper<BmOjLabel> wrapper = Wrappers.lambdaQuery(BmOjLabel.class)
                .eq(BmOjLabel::getCategoryId, categoryId);
        if (!bmOjLabelMapper.selectList(wrapper).isEmpty()) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "该分类下有关联标签，请先删除关联标签");
        }

        int b = bmOjCategoryMapper.deleteById(categoryId);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    @Override
    public void update(BmOjCategoryEdit edit) {
        BmOjCategory bmOjCategory = selectById(edit.getId());
        if (Objects.isNull(bmOjCategory)) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "分类不存在");
        }

        // 非顶级节点
        String ancestors = "0";
        if (bmOjCategory.getParentId() != 0) {
            BmOjCategory parentNode = selectById(edit.getParentId());
            ancestors = parentNode.getAncestors() + "," + parentNode.getId();
        }

        LambdaUpdateWrapper<BmOjCategory> wrapper = Wrappers.lambdaUpdate(BmOjCategory.class);
        wrapper.eq(BmOjCategory::getId, edit.getId())
                .set(BmOjCategory::getCategoryName, edit.getCategoryName())
                .set(BmOjCategory::getParentId, edit.getParentId())
                // 设置父级id不为0时，更新ancestors字段
                .set(BmOjCategory::getAncestors, ancestors);
        int b = bmOjCategoryMapper.update(wrapper);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "修改失败");
        }
    }

    @Override
    public List<BmOjCategoryVo> tree() {
        List<BmOjCategory> bmOjCategoryList = bmOjCategoryMapper.selectList(Wrappers.lambdaQuery(BmOjCategory.class));
        if (CollectionUtils.isNotEmpty(bmOjCategoryList)) {
            List<BmOjCategoryDTO> bmOjCategoryDTOList = BmOjCategoryStructMapper.INSTANCE.entityList2DtoList(bmOjCategoryList);
            return BmOjCategoryStructMapper.INSTANCE.dtoList2VoList(bmOjCategoryDTOList);
        }
        return Collections.emptyList();
    }

    /**
     * 获取子分类
     */
    private List<BmOjCategory> getChildren(Long categoryId) {
        LambdaQueryWrapper<BmOjCategory> wrapper = Wrappers.lambdaQuery(BmOjCategory.class);
        wrapper.eq(BmOjCategory::getParentId, categoryId);
        return bmOjCategoryMapper.selectList(wrapper);
    }
}
