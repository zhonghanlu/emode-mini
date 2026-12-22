package com.mini.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.course.BmCourseStuPic;

/**
 * <p>
 * 学生上课图片信息 服务类
 * </p>
 *
 * @author zhl
 * @since 2024-12-31
 */
public interface BmCourseStuPicService extends IService<BmCourseStuPic> {

    void delByCourseIdAndStuIdAndFileId(Long courseId, Long stuId, Long picId);
}
