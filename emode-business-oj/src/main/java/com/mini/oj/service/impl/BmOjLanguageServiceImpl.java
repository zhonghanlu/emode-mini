package com.mini.oj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.LastSql;
import com.mini.common.enums.str.CourseType;
import com.mini.oj.mapper.BmOjLanguageMapper;
import com.mini.oj.service.BmOjLanguageService;
import com.mini.pojo.entity.pc.BmOjLanguage;
import com.mini.pojo.mapper.pc.BmOjLanguageStructMapper;
import com.mini.pojo.model.dto.pc.BmOjLanguageDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 语言参数配置表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Service
@RequiredArgsConstructor
public class BmOjLanguageServiceImpl extends ServiceImpl<BmOjLanguageMapper, BmOjLanguage> implements BmOjLanguageService {

    private final BmOjLanguageMapper bmOjLanguageMapper;

    @Override
    public BmOjLanguageDTO selectByLanguage(CourseType language) {
        LambdaQueryWrapper<BmOjLanguage> wrapper = Wrappers.lambdaQuery(BmOjLanguage.class);
        wrapper.eq(BmOjLanguage::getLanguage, language)
                .last(LastSql.LIMIT_ONE);
        return BmOjLanguageStructMapper.INSTANCE.entity2Dto(bmOjLanguageMapper.selectOne(wrapper));
    }

    @Override
    public List<BmOjLanguageDTO> selectAllTemplate() {
        LambdaQueryWrapper<BmOjLanguage> wrapper = Wrappers.lambdaQuery(BmOjLanguage.class);
        return BmOjLanguageStructMapper.INSTANCE.entityLise2DtoList(bmOjLanguageMapper.selectList(wrapper));
    }
}
