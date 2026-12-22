package com.mini.oj.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.common.enums.str.CourseType;
import com.mini.pojo.entity.pc.BmOjLanguage;
import com.mini.pojo.model.dto.pc.BmOjLanguageDTO;

import java.util.List;

/**
 * <p>
 * 语言参数配置表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
public interface BmOjLanguageService extends IService<BmOjLanguage> {

    BmOjLanguageDTO selectByLanguage(CourseType language);

    List<BmOjLanguageDTO> selectAllTemplate();
}
