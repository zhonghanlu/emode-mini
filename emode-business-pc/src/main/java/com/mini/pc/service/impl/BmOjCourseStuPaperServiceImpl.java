package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.YesOrNo;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.pc.mapper.BmOjCourseStuPaperMapper;
import com.mini.pc.service.BmOjCourseStuPaperService;
import com.mini.pojo.entity.pc.BmOjCourseStuPaper;
import com.mini.pojo.model.dto.pc.BmOjCourseStuPaperDTO;
import com.mini.pojo.model.query.pc.BmOjHomeworkBackQuery;
import com.mini.pojo.model.vo.pc.BmOjHomeworkVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 课程试卷学生关联表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-05-09
 */
@Service
@RequiredArgsConstructor
public class BmOjCourseStuPaperServiceImpl extends ServiceImpl<BmOjCourseStuPaperMapper, BmOjCourseStuPaper> implements BmOjCourseStuPaperService {

    private final BmOjCourseStuPaperMapper bmOjCourseStuPaperMapper;

    @Override
    public int batchSave(List<BmOjCourseStuPaper> bmOjCourseStuPaperList) {
        return bmOjCourseStuPaperMapper.batchSave(bmOjCourseStuPaperList);
    }

    @Override
    public void updateStatus(Long onlyRelationId, YesOrNo yesOrNo) {
        LambdaUpdateWrapper<BmOjCourseStuPaper> updateWrapper = Wrappers.lambdaUpdate(BmOjCourseStuPaper.class)
                .set(BmOjCourseStuPaper::getStatus, yesOrNo)
                .eq(BmOjCourseStuPaper::getId, onlyRelationId);
        int b = bmOjCourseStuPaperMapper.update(updateWrapper);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新错误");
        }
    }

    @Override
    public List<BmOjCourseStuPaperDTO> selectByStudentIdAndTime(Long studentId, LocalDateTime yearStartTime, LocalDateTime yearEndTime) {
        return bmOjCourseStuPaperMapper.selectByStudentIdAndTime(studentId, yearStartTime, yearEndTime);
    }

    @Override
    public IPage<BmOjHomeworkVo> selectPage(BmOjHomeworkBackQuery query) {
        return bmOjCourseStuPaperMapper.page(query, query.build());
    }

    @Override
    public List<BmOjCourseStuPaper> selectByCourseId(Long courseId) {
        LambdaQueryWrapper<BmOjCourseStuPaper> wrapper = Wrappers.lambdaQuery(BmOjCourseStuPaper.class);
        wrapper.eq(BmOjCourseStuPaper::getCourseId, courseId)
                .eq(BmOjCourseStuPaper::getDelFlag, Delete.NO);
        return bmOjCourseStuPaperMapper.selectList(wrapper);
    }

    @Override
    public Map<Long, Long> selectByCourseIdAndStuIdAndPaperId(Long courseId, Long paperId, Set<Long> stuIdList) {
        if (stuIdList == null || stuIdList.isEmpty()) {
            return Collections.emptyMap();
        }

        LambdaQueryWrapper<BmOjCourseStuPaper> wrapper = Wrappers.lambdaQuery(BmOjCourseStuPaper.class);
        wrapper.eq(BmOjCourseStuPaper::getCourseId, courseId)
                .eq(BmOjCourseStuPaper::getPaperId, paperId)
                .in(BmOjCourseStuPaper::getStuId, stuIdList)
                .eq(BmOjCourseStuPaper::getDelFlag, Delete.NO);
        return bmOjCourseStuPaperMapper.selectList(wrapper)
                .stream()
                .collect(Collectors.toMap(BmOjCourseStuPaper::getStuId, BmOjCourseStuPaper::getId));
    }
}
