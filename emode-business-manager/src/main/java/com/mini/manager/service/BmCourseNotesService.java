package com.mini.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.common.enums.str.CourseFileType;
import com.mini.pojo.entity.course.BmCourseNotes;

/**
 * <p>
 * 课程讲义与课堂作业 服务类
 * </p>
 *
 * @author zhl
 * @since 2024-12-31
 */
public interface BmCourseNotesService extends IService<BmCourseNotes> {

    void deleteByCourseIdAndFileType(Long courseId, CourseFileType courseFileType);
}
