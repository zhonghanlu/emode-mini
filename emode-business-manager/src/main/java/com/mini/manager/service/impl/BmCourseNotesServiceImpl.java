package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.CourseFileType;
import com.mini.manager.mapper.BmCourseNotesMapper;
import com.mini.manager.service.BmCourseNotesService;
import com.mini.pojo.entity.course.BmCourseNotes;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 课程讲义与课堂作业 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2024-12-31
 */
@Service
@RequiredArgsConstructor
public class BmCourseNotesServiceImpl extends ServiceImpl<BmCourseNotesMapper, BmCourseNotes> implements BmCourseNotesService {

    private final BmCourseNotesMapper courseNotesMapper;

    @Override
    public void deleteByCourseIdAndFileType(Long courseId, CourseFileType courseFileType) {
        LambdaUpdateWrapper<BmCourseNotes> updateWrapper = Wrappers.lambdaUpdate(BmCourseNotes.class);
        updateWrapper.eq(BmCourseNotes::getCourseId, courseId)
                .eq(BmCourseNotes::getFileType, courseFileType)
                .set(BmCourseNotes::getDelFlag, Delete.YES);
        courseNotesMapper.update(updateWrapper);
    }
}
