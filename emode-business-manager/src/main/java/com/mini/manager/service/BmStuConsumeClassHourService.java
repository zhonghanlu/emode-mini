package com.mini.manager.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.org.BmStuConsumeClassHour;
import com.mini.pojo.model.dto.org.BmStuConsumeClassHourDTO;
import com.mini.pojo.model.query.org.BmStuConsumeClassHourQuery;

import java.util.List;

/**
 * <p>
 * 学生课时消耗表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-05-14
 */
public interface BmStuConsumeClassHourService extends IService<BmStuConsumeClassHour> {

    IPage<BmStuConsumeClassHourDTO> page(BmStuConsumeClassHourQuery query);

    void batchSave(List<BmStuConsumeClassHourDTO> bmStuConsumeClassHourDTOList);

}
