package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.LastSql;
import com.mini.manager.mapper.BmStudentConstantMapper;
import com.mini.manager.service.BmStudentConstantService;
import com.mini.pojo.entity.org.BmStudentConstant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 学生学校与年级常量数据表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2024-12-10
 */
@Service
@RequiredArgsConstructor
public class BmStudentConstantServiceImpl extends ServiceImpl<BmStudentConstantMapper, BmStudentConstant> implements BmStudentConstantService {

    private final BmStudentConstantMapper bmStudentConstantMapper;

    @Override
    public BmStudentConstant selectBySchoolId(Long stuCurSchoolId) {
        LambdaQueryWrapper<BmStudentConstant> wrapper = Wrappers.lambdaQuery(BmStudentConstant.class);

        wrapper.eq(BmStudentConstant::getId, stuCurSchoolId)
                .eq(BmStudentConstant::getType, BmStudentConstant.SCHOOL_TYPE)
                .last(LastSql.LIMIT_ONE);
        return bmStudentConstantMapper.selectOne(wrapper);
    }

    @Override
    public BmStudentConstant selectByGradeId(Long stuCurGradeId) {
        LambdaQueryWrapper<BmStudentConstant> wrapper = Wrappers.lambdaQuery(BmStudentConstant.class);

        wrapper.eq(BmStudentConstant::getId, stuCurGradeId)
                .eq(BmStudentConstant::getType, BmStudentConstant.GRADE_TYPE)
                .last(LastSql.LIMIT_ONE);
        return bmStudentConstantMapper.selectOne(wrapper);
    }
}
