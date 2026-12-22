package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.number.Delete;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.manager.mapper.BmStuConsumeClassHourMapper;
import com.mini.manager.service.BmStuConsumeClassHourService;
import com.mini.pojo.entity.org.BmStuConsumeClassHour;
import com.mini.pojo.mapper.org.BmStuConsumeClassHourStructMapper;
import com.mini.pojo.model.dto.org.BmStuConsumeClassHourDTO;
import com.mini.pojo.model.query.org.BmStuConsumeClassHourQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 学生课时消耗表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-05-14
 */
@Service
@RequiredArgsConstructor
public class BmStuConsumeClassHourServiceImpl extends ServiceImpl<BmStuConsumeClassHourMapper, BmStuConsumeClassHour> implements BmStuConsumeClassHourService {

    private final BmStuConsumeClassHourMapper bmStuConsumeClassHourMapper;

    @Override
    public IPage<BmStuConsumeClassHourDTO> page(BmStuConsumeClassHourQuery query) {
        return bmStuConsumeClassHourMapper.page(query, query.build());
    }

    @Override
    public void batchSave(List<BmStuConsumeClassHourDTO> bmStuConsumeClassHourDTOList) {
        List<BmStuConsumeClassHour> bmStuConsumeClassHourList = BmStuConsumeClassHourStructMapper.INSTANCE.dtoList2EntityList(bmStuConsumeClassHourDTOList);

        bmStuConsumeClassHourList.forEach(item -> {
            if (Objects.isNull(item.getId())) {
                item.setId(IDGenerator.next());
            }
            item.setDelFlag(Delete.NO);
        });

        boolean b = bmStuConsumeClassHourMapper.saveBatch(bmStuConsumeClassHourList);

        if (!b) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "批量新增失败");
        }
    }
}
