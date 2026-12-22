package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.IntentionCurTime;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.manager.mapper.BmTeacherIntentionMapper;
import com.mini.manager.service.BmTeacherIntentionService;
import com.mini.pojo.entity.org.BmTeacherIntention;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 教师意向时间关联表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2024-12-16
 */
@Service
@RequiredArgsConstructor
public class BmTeacherIntentionServiceImpl extends ServiceImpl<BmTeacherIntentionMapper, BmTeacherIntention> implements BmTeacherIntentionService {

    private final BmTeacherIntentionMapper bmTeacherIntentionMapper;

    @Override
    public List<BmTeacherIntention> getTeacherIntentionListByIdList(List<Long> teacherIdList) {
        LambdaQueryWrapper<BmTeacherIntention> wrapper = Wrappers.lambdaQuery(BmTeacherIntention.class);
        wrapper.in(BmTeacherIntention::getTeacherId, teacherIdList)
                .eq(BmTeacherIntention::getDelFlag, Delete.NO);
        return bmTeacherIntentionMapper.selectList(wrapper);
    }

    @Override
    public List<BmTeacherIntention> getTeacherIntentionListByListParam(List<Long> teacherIdList, List<IntentionCurTime> intentionCurTimeList) {
        LambdaQueryWrapper<BmTeacherIntention> wrapper = Wrappers.lambdaQuery(BmTeacherIntention.class);
        wrapper.in(BmTeacherIntention::getTeacherId, teacherIdList)
                .in(BmTeacherIntention::getIntentionCurTime, intentionCurTimeList)
                .isNull(BmTeacherIntention::getClassGradeId)
                .isNull(BmTeacherIntention::getClassGradeName)
                .eq(BmTeacherIntention::getDelFlag, Delete.NO);
        return bmTeacherIntentionMapper.selectList(wrapper);
    }

    @Override
    public List<BmTeacherIntention> getClassIntentionListByIntentionCurTime(IntentionCurTime intentionCurTime) {
        LambdaQueryWrapper<BmTeacherIntention> wrapper = Wrappers.lambdaQuery(BmTeacherIntention.class);
        wrapper.in(BmTeacherIntention::getIntentionCurTime, intentionCurTime)
                .isNull(BmTeacherIntention::getClassGradeId)
                .isNull(BmTeacherIntention::getClassGradeName)
                .eq(BmTeacherIntention::getDelFlag, Delete.NO);
        return bmTeacherIntentionMapper.selectList(wrapper);
    }

    @Override
    public void batchUpdateClassGrade(List<BmTeacherIntention> bmTeacherIntentionDbList) {
        // 数据量不多直接    循环更新
        LambdaUpdateWrapper<BmTeacherIntention> wrapper = Wrappers.lambdaUpdate(BmTeacherIntention.class);
        bmTeacherIntentionDbList.forEach(item -> {
            wrapper.eq(BmTeacherIntention::getIntentionCurTime, item.getIntentionCurTime())
                    .eq(BmTeacherIntention::getTeacherId, item.getTeacherId())
                    .set(BmTeacherIntention::getClassGradeId, item.getClassGradeId())
                    .set(BmTeacherIntention::getClassGradeName, item.getClassGradeName());
            int b = bmTeacherIntentionMapper.update(wrapper);
            if (b <= 0) {
                throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新待分班数据失败");
            }
            wrapper.clear();
        });
    }

    @Override
    public BmTeacherIntention getTeacherIntentionByTeacherIdAndIntentionCurTime(Long teacherId, IntentionCurTime intentionCurTime) {
        LambdaQueryWrapper<BmTeacherIntention> wrapper = Wrappers.lambdaQuery(BmTeacherIntention.class);
        wrapper.eq(BmTeacherIntention::getTeacherId, teacherId)
                .eq(BmTeacherIntention::getIntentionCurTime, intentionCurTime)
                .isNotNull(BmTeacherIntention::getClassGradeId)
                .isNotNull(BmTeacherIntention::getClassGradeName)
                .eq(BmTeacherIntention::getDelFlag, Delete.NO)
                .last(LastSql.LIMIT_ONE);
        return bmTeacherIntentionMapper.selectOne(wrapper);
    }

    @Override
    public void clearTeacherIntention(Long teacherId, List<IntentionCurTime> intentionCurTimeList) {
        LambdaUpdateWrapper<BmTeacherIntention> wrapper = Wrappers.lambdaUpdate(BmTeacherIntention.class)
                .eq(BmTeacherIntention::getTeacherId, teacherId)
                .in(BmTeacherIntention::getIntentionCurTime, intentionCurTimeList)
                .set(BmTeacherIntention::getClassGradeId, null)
                .set(BmTeacherIntention::getClassGradeName, null)
                .eq(BmTeacherIntention::getDelFlag, Delete.NO);
        int b = bmTeacherIntentionMapper.update(wrapper);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "教师意向时间处理失败");
        }
    }

    @Override
    public void delByClassGradeId(long id) {
        LambdaUpdateWrapper<BmTeacherIntention> updateWrapper = Wrappers.lambdaUpdate(BmTeacherIntention.class);
        updateWrapper.eq(BmTeacherIntention::getClassGradeId, id)
                .set(BmTeacherIntention::getClassGradeId, null)
                .set(BmTeacherIntention::getClassGradeName, null);
        int b = bmTeacherIntentionMapper.update(updateWrapper);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "班级结束失败");
        }
    }
}
