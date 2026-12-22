package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.number.Delete;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.manager.mapper.BmCourseMapper;
import com.mini.manager.mapper.BmCourseScheduleItemMapper;
import com.mini.manager.service.BmCourseScheduleItemService;
import com.mini.pojo.entity.course.BmCourse;
import com.mini.pojo.entity.course.BmCourseScheduleItem;
import com.mini.pojo.model.dto.course.BmCourseScheduleItemDTO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 课表内容主体表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2024-11-19
 */
@Service
@RequiredArgsConstructor
public class BmCourseScheduleItemServiceImpl extends ServiceImpl<BmCourseScheduleItemMapper, BmCourseScheduleItem> implements BmCourseScheduleItemService {

    private final BmCourseScheduleItemMapper bmCourseScheduleItemMapper;

    private final BmCourseMapper bmCourseMapper;

    @Override
    public int existsCourseScheduleItem(long id) {
        return bmCourseScheduleItemMapper.existsCourseScheduleItem(id);
    }

    @Override
    public List<Long> delByCourseScheduleId(long id) {
        // 查询数据
        LambdaQueryWrapper<BmCourseScheduleItem> wrapper1 = Wrappers.lambdaQuery(BmCourseScheduleItem.class);
        wrapper1.eq(BmCourseScheduleItem::getCurScheduleId, id)
                .eq(BmCourseScheduleItem::getDelFlag, Delete.NO);
        List<BmCourseScheduleItem> bmCourseScheduleItemList = bmCourseScheduleItemMapper.selectList(wrapper1);

        // 删除从表数据
        LambdaUpdateWrapper<BmCourseScheduleItem> wrapper = Wrappers.lambdaUpdate(BmCourseScheduleItem.class);
        wrapper.eq(BmCourseScheduleItem::getCurScheduleId, id)
                .eq(BmCourseScheduleItem::getDelFlag, Delete.NO)
                .set(BmCourseScheduleItem::getDelFlag, Delete.YES);
        int a = bmCourseScheduleItemMapper.update(wrapper);
        if (a <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }

        return bmCourseScheduleItemList.stream()
                .map(BmCourseScheduleItem::getCurId)
                .collect(Collectors.toList());
    }

    @Override
    public List<BmCourseScheduleItem> selectByCourseScheduleId(Long id) {
        LambdaQueryWrapper<BmCourseScheduleItem> wrapper = Wrappers.lambdaQuery(BmCourseScheduleItem.class);
        wrapper.eq(BmCourseScheduleItem::getCurScheduleId, id)
                .eq(BmCourseScheduleItem::getDelFlag, Delete.NO);
        return bmCourseScheduleItemMapper.selectList(wrapper);
    }

    @Override
    public void deleteBatch(List<Long> toDeleteItemList) {
        if (CollectionUtils.isEmpty(toDeleteItemList)) {
            return;
        }

        LambdaUpdateWrapper<BmCourseScheduleItem> updateWrapper = Wrappers.lambdaUpdate(BmCourseScheduleItem.class);
        updateWrapper.in(BmCourseScheduleItem::getId, toDeleteItemList)
                .set(BmCourseScheduleItem::getDelFlag, Delete.YES);
        int a = bmCourseScheduleItemMapper.update(updateWrapper);
        if (a <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    @Override
    public void updateBatch(List<BmCourseScheduleItemDTO> toUpdateItemList) {
        if (CollectionUtils.isEmpty(toUpdateItemList)) {
            return;
        }

        int a = bmCourseScheduleItemMapper.updateBatch(toUpdateItemList);
        if (a <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新失败");
        }
    }

    @Override
    public void deleteByClassGradeId(long id) {
        LambdaQueryWrapper<BmCourse> queryWrapper = Wrappers.lambdaQuery(BmCourse.class);
        queryWrapper.eq(BmCourse::getClassGradeId, id)
                .eq(BmCourse::getDelFlag, Delete.NO);

        List<BmCourse> bmCourseList = bmCourseMapper.selectList(queryWrapper);

        if (CollectionUtils.isNotEmpty(bmCourseList)) {
            List<Long> courseIdList = bmCourseList.stream()
                    .map(BmCourse::getId)
                    .collect(Collectors.toList());
            LambdaUpdateWrapper<BmCourseScheduleItem> updateWrapper = Wrappers.lambdaUpdate(BmCourseScheduleItem.class);
            updateWrapper.in(BmCourseScheduleItem::getCurId, courseIdList)
                    .eq(BmCourseScheduleItem::getDelFlag, Delete.NO)
                    .set(BmCourseScheduleItem::getDelFlag, Delete.YES);
            int a = bmCourseScheduleItemMapper.update(updateWrapper);
            if (a < 0) {
                throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除课表内容失败");
            }
        }
    }
}
