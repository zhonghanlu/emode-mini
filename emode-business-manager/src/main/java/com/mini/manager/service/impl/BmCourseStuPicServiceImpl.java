package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.enums.number.Delete;
import com.mini.manager.mapper.BmCourseStuPicMapper;
import com.mini.manager.service.BmCourseStuPicService;
import com.mini.pojo.entity.course.BmCourseStuPic;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 学生上课图片信息 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2024-12-31
 */
@Service
@RequiredArgsConstructor
public class BmCourseStuPicServiceImpl extends ServiceImpl<BmCourseStuPicMapper, BmCourseStuPic> implements BmCourseStuPicService {

    private final BmCourseStuPicMapper courseStuPicMapper;

    @Override
    public void delByCourseIdAndStuIdAndFileId(Long courseId, Long stuId, Long picId) {
        LambdaUpdateWrapper<BmCourseStuPic> updateWrapper = Wrappers.lambdaUpdate(BmCourseStuPic.class);
        updateWrapper.eq(BmCourseStuPic::getCourseId, courseId)
                .eq(BmCourseStuPic::getStuId, stuId)
                .eq(BmCourseStuPic::getPicId, picId)
                .set(BmCourseStuPic::getDelFlag, Delete.YES);
        courseStuPicMapper.update(updateWrapper);
    }
}
