package com.mini.pc.service.impl;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.number.Delete;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.mybatis.CommonMybatisUtil;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.mapper.BmOjOptionSubmitMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.pc.service.BmOjOptionSubmitService;
import com.mini.pojo.entity.pc.BmOjOptionSubmit;
import com.mini.pojo.mapper.pc.BmOjOptionSubmitStructMapper;
import com.mini.pojo.model.dto.pc.BmOjOptionSubmitDTO;
import com.mini.pojo.model.dto.pc.BmOjSubmitPaperOptionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 学生选择题提交记录表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-05-09
 */
@Service
@RequiredArgsConstructor
public class BmOjOptionSubmitServiceImpl extends ServiceImpl<BmOjOptionSubmitMapper, BmOjOptionSubmit> implements BmOjOptionSubmitService {

    private final BmOjOptionSubmitMapper bmOjOptionSubmitMapper;

    @Override
    public void add(BmOjOptionSubmitDTO bmOjOptionSubmitDTO) {
        BmOjOptionSubmit bmOjOptionSubmit = BmOjOptionSubmitStructMapper.INSTANCE.dto2Entity(bmOjOptionSubmitDTO);

        if (Objects.isNull(bmOjOptionSubmit.getId())) {
            bmOjOptionSubmit.setId(IDGenerator.next());
        }

        if (Objects.isNull(bmOjOptionSubmit.getPaperId())) {
            bmOjOptionSubmit.setPaperId(0L);
        }

        bmOjOptionSubmit.setDelFlag(Delete.NO);

        int b = bmOjOptionSubmitMapper.insert(bmOjOptionSubmit);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }
    }

    @Override
    public BmOjOptionSubmitDTO selectBySubmitId(Long submitId) {
        BmOjOptionSubmit bmOjOptionSubmit = CommonMybatisUtil.getById(submitId, bmOjOptionSubmitMapper);
        return BmOjOptionSubmitStructMapper.INSTANCE.entity2Dto(bmOjOptionSubmit);
    }


    @Override
    public List<BmOjSubmitPaperOptionDTO> submitPaperOptionData(Long onlyRelationId, Long paperId, LocalDateTime createTime) {
        List<BmOjSubmitPaperOptionDTO> paperOptionDTOList = bmOjOptionSubmitMapper.selectPaperOptionData(onlyRelationId, paperId, createTime);
        paperOptionDTOList.forEach(paperOptionDTO -> {
            Set<Long> optionIdList = Arrays.stream(paperOptionDTO.getOptionInput().split(","))
                    .map(Long::parseLong)
                    .collect(Collectors.toSet());
            paperOptionDTO.setOptionIdList(optionIdList);
        });
        return paperOptionDTOList;
    }
}
