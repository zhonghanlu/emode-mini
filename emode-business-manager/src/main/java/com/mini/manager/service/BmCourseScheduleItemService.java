package com.mini.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.course.BmCourseScheduleItem;
import com.mini.pojo.model.dto.course.BmCourseScheduleItemDTO;

import java.util.List;

/**
 * <p>
 * 课表内容主体表 服务类
 * </p>
 *
 * @author zhl
 * @since 2024-11-19
 */
public interface BmCourseScheduleItemService extends IService<BmCourseScheduleItem> {

    int existsCourseScheduleItem(long id);

    /**
     * 删除课表内容主体表
     *
     * @param id 课表id
     * @return 课程id
     */
    List<Long> delByCourseScheduleId(long id);

    /**
     * 根据课表id查询课表内容主体表
     *
     * @param id 课表id
     * @return 课表内容主体表
     */
    List<BmCourseScheduleItem> selectByCourseScheduleId(Long id);

    /**
     * 批量删除课表内容主体表
     */
    void deleteBatch(List<Long> toDeleteItemList);

    /**
     * 批量更新课表内容主体表
     */
    void updateBatch(List<BmCourseScheduleItemDTO> toUpdateItemList);

    /**
     * 根据班级id删除课表内容主体表
     */
    void deleteByClassGradeId(long id);
}
