package com.mini.pc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mini.pojo.entity.pc.BmOjCourseStuPaper;
import com.mini.pojo.model.dto.pc.BmOjCourseStuPaperDTO;
import com.mini.pojo.model.query.pc.BmOjHomeworkBackQuery;
import com.mini.pojo.model.vo.pc.BmOjHomeworkVo;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 课程试卷学生关联表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-05-09
 */
public interface BmOjCourseStuPaperMapper extends BaseMapper<BmOjCourseStuPaper> {

    int batchSave(@Param("list") List<BmOjCourseStuPaper> bmOjCourseStuPaperList);

    List<BmOjCourseStuPaperDTO> selectByStudentIdAndTime(@Param("studentId") Long studentId, @Param("startTime") LocalDateTime yearStartTime, @Param("endTime") LocalDateTime yearEndTime);

    IPage<BmOjHomeworkVo> page(@Param("query") BmOjHomeworkBackQuery query, Page<BmOjHomeworkVo> build);
}
