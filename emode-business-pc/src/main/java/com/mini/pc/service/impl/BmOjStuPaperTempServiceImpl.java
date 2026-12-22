package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.number.Delete;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.mapper.BmOjStuPaperTempMapper;
import com.mini.pc.service.BmOjStuPaperTempService;
import com.mini.pojo.entity.pc.BmOjStuPaperTemp;
import com.mini.pojo.mapper.pc.BmOjStuPaperTempStructMapper;
import com.mini.pojo.model.dto.pc.BmOjStuPaperTempDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户试卷草稿表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-05-12
 */
@Service
@RequiredArgsConstructor
public class BmOjStuPaperTempServiceImpl extends ServiceImpl<BmOjStuPaperTempMapper, BmOjStuPaperTemp> implements BmOjStuPaperTempService {

    private final BmOjStuPaperTempMapper bmOjStuPaperTempMapper;

    @Override
    public void saveTemp(List<BmOjStuPaperTempDTO> dtoList) {
        List<BmOjStuPaperTemp> bmOjStuPaperTempList = BmOjStuPaperTempStructMapper.INSTANCE.dtoList2EntityList(dtoList);

        // 检查id
        bmOjStuPaperTempList.forEach(bmOjStuPaperTemp -> {
            if (Objects.isNull(bmOjStuPaperTemp.getId())) {
                bmOjStuPaperTemp.setId(IDGenerator.next());
            }
            bmOjStuPaperTemp.setDelFlag(Delete.NO);
        });

        int b = bmOjStuPaperTempMapper.batchSave(bmOjStuPaperTempList);

        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }
    }

    @Override
    public void updateTemp(List<BmOjStuPaperTempDTO> dtoList) {
        // 此处不做任何检查直接更新
        List<BmOjStuPaperTemp> bmOjStuPaperTempList = BmOjStuPaperTempStructMapper.INSTANCE.dtoList2EntityList(dtoList);
        boolean b = updateBatchById(bmOjStuPaperTempList);
        if (!b) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新失败");
        }
    }

    @Override
    public List<BmOjStuPaperTempDTO> selectByPaperId(Long onlyRelationId, Long paperId, Long studentId) {
        List<BmOjStuPaperTemp> bmOjStuPaperTempList = getBmOjStuPaperTempList(onlyRelationId, paperId, studentId);
        return BmOjStuPaperTempStructMapper.INSTANCE.entityList2DtoList(bmOjStuPaperTempList);
    }

    @Override
    public void delByOnlyRelationId(Long onlyRelationId, Long paperId, Long studentId) {
        List<BmOjStuPaperTemp> bmOjStuPaperTempList = getBmOjStuPaperTempList(onlyRelationId, paperId, studentId);
        if (bmOjStuPaperTempList.isEmpty()) {
            return;
        }
        List<Long> idList = bmOjStuPaperTempList.stream().map(BmOjStuPaperTemp::getId).collect(Collectors.toList());
        LambdaUpdateWrapper<BmOjStuPaperTemp> updateWrapper = Wrappers.lambdaUpdate(BmOjStuPaperTemp.class);
        updateWrapper.in(BmOjStuPaperTemp::getId, idList)
                .set(BmOjStuPaperTemp::getDelFlag, Delete.YES);
        int a = bmOjStuPaperTempMapper.update(updateWrapper);
        if (a <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    /**
     * 获取用户试卷草稿列表
     *
     * @param onlyRelationId 唯一分配id
     * @param paperId        试卷id
     * @param studentId      学生id
     * @return List<BmOjStuPaperTemp>
     */
    private List<BmOjStuPaperTemp> getBmOjStuPaperTempList(Long onlyRelationId, Long paperId, Long studentId) {
        LambdaQueryWrapper<BmOjStuPaperTemp> wrapper = Wrappers.lambdaQuery(BmOjStuPaperTemp.class);
        wrapper.eq(BmOjStuPaperTemp::getOnlyRelationId, onlyRelationId)
                .eq(BmOjStuPaperTemp::getPaperId, paperId)
                .eq(BmOjStuPaperTemp::getStuId, studentId)
                .eq(BmOjStuPaperTemp::getDelFlag, Delete.NO);
        return bmOjStuPaperTempMapper.selectList(wrapper);
    }
}
