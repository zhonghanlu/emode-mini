package com.mini.pc.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.common.enums.str.YesOrNo;
import com.mini.pojo.entity.pc.BmOjCourseStuPaper;
import com.mini.pojo.model.dto.pc.BmOjCourseStuPaperDTO;
import com.mini.pojo.model.query.pc.BmOjHomeworkBackQuery;
import com.mini.pojo.model.vo.pc.BmOjHomeworkVo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 课程试卷学生关联表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-05-09
 */
public interface BmOjCourseStuPaperService extends IService<BmOjCourseStuPaper> {

    /**
     * 批量保存
     */
    int batchSave(List<BmOjCourseStuPaper> bmOjCourseStuPaperList);

    /**
     * 修改状态
     */
    void updateStatus(Long onlyRelationId, YesOrNo yesOrNo);

    /**
     * 根据学生id和时间查询
     */
    List<BmOjCourseStuPaperDTO> selectByStudentIdAndTime(Long studentId, LocalDateTime yearStartTime, LocalDateTime yearEndTime);

    /**
     * 作业分配列表
     */
    IPage<BmOjHomeworkVo> selectPage(BmOjHomeworkBackQuery query);

    /**
     * 根据课程id查询
     */
    List<BmOjCourseStuPaper> selectByCourseId(Long courseId);

    /**
     * 根据课程id、学生id、试卷id查询
     */
    Map<Long, Long> selectByCourseIdAndStuIdAndPaperId(Long courseId, Long paperId, Set<Long> stuIdList);
}
