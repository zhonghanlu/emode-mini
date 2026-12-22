package com.mini.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.org.BmStudentConstant;

/**
 * <p>
 * 学生学校与年级常量数据表 服务类
 * </p>
 *
 * @author zhl
 * @since 2024-12-10
 */
public interface BmStudentConstantService extends IService<BmStudentConstant> {

    BmStudentConstant selectBySchoolId(Long stuCurSchoolId);

    BmStudentConstant selectByGradeId(Long stuCurGradeId);
}
