package com.emode.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.emode.common.constant.ErrorCodeConstant;
import com.emode.common.constant.LastSql;
import com.emode.common.enums.number.Delete;
import com.emode.common.exception.service.EModeServiceException;
import com.emode.common.utils.mybatis.CommonMybatisUtil;
import com.emode.common.utils.webmvc.IDGenerator;
import com.emode.example.demo.entity.DemoItem;
import com.emode.example.demo.mapper.DemoItemMapper;
import com.emode.example.demo.mapperstruct.DemoItemStructMapper;
import com.emode.example.demo.model.dto.DemoItemDTO;
import com.emode.example.demo.model.query.DemoItemQuery;
import com.emode.example.demo.service.IDemoItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * CRUD 模板示例服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DemoItemServiceImpl implements IDemoItemService {

    private final DemoItemMapper demoItemMapper;

    @Override
    public void insert(DemoItemDTO dto) {
        checkCodeUnique(dto.getCode(), null);
        dto.setId(IDGenerator.next());
        DemoItem entity = DemoItemStructMapper.INSTANCE.dto2Entity(dto);
        entity.setDelFlag(Delete.NO);
        if (demoItemMapper.insert(entity) <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }
    }

    @Override
    public void update(DemoItemDTO dto) {
        DemoItem exist = CommonMybatisUtil.getById(dto.getId(), demoItemMapper);
        if (Objects.isNull(exist)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前id不存在");
        }
        checkCodeUnique(dto.getCode(), dto.getId());
        DemoItem entity = DemoItemStructMapper.INSTANCE.dto2Entity(dto);
        if (demoItemMapper.updateById(entity) <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "修改失败");
        }
    }

    @Override
    public void del(long id) {
        DemoItem exist = CommonMybatisUtil.getById(id, demoItemMapper);
        if (Objects.isNull(exist)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前id不存在");
        }
        exist.setDelFlag(Delete.YES);
        if (demoItemMapper.updateById(exist) <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    @Override
    public IPage<DemoItemDTO> selectPage(DemoItemQuery query) {
        LambdaQueryWrapper<DemoItem> wrapper = Wrappers.lambdaQuery(DemoItem.class);
        wrapper.eq(DemoItem::getDelFlag, Delete.NO)
                .like(StringUtils.isNotBlank(query.getName()), DemoItem::getName, query.getName())
                .like(StringUtils.isNotBlank(query.getCode()), DemoItem::getCode, query.getCode())
                .eq(Objects.nonNull(query.getStatus()), DemoItem::getStatus, query.getStatus())
                .orderByAsc(DemoItem::getSort)
                .orderByDesc(DemoItem::getCreateTime);
        IPage<DemoItem> page = demoItemMapper.selectPage(query.build(), wrapper);
        return page.convert(DemoItemStructMapper.INSTANCE::entity2Dto);
    }

    @Override
    public DemoItemDTO getById(long id) {
        DemoItem entity = CommonMybatisUtil.getById(id, demoItemMapper);
        if (Objects.isNull(entity)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前id不存在");
        }
        return DemoItemStructMapper.INSTANCE.entity2Dto(entity);
    }

    private void checkCodeUnique(String code, Long excludeId) {
        if (StringUtils.isBlank(code)) {
            return;
        }
        LambdaQueryWrapper<DemoItem> wrapper = Wrappers.lambdaQuery(DemoItem.class);
        wrapper.eq(DemoItem::getCode, code)
                .eq(DemoItem::getDelFlag, Delete.NO)
                .ne(Objects.nonNull(excludeId), DemoItem::getId, excludeId)
                .last(LastSql.LIMIT_ONE);
        if (Objects.nonNull(demoItemMapper.selectOne(wrapper))) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "编码已存在：" + code);
        }
    }
}
