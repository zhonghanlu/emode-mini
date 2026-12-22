package com.mini.pc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mini.pojo.entity.pc.BmOjTestPaper;
import com.mini.pojo.model.dto.pc.BmOjTestPaperDTO;
import com.mini.pojo.model.dto.pc.BmOjTestPaperProblemDTO;
import com.mini.pojo.model.query.pc.BmOjHomeworkQuery;
import com.mini.pojo.model.query.pc.BmOjTestPaperQuery;
import com.mini.pojo.model.vo.operate.BmOjHomeworkHomeVo;
import com.mini.pojo.model.vo.pc.BmOjTestPaperSelfVo;
import com.mini.pojo.model.vo.pc.BmOjTpItemDetailVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 试卷表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
public interface BmOjTestPaperMapper extends BaseMapper<BmOjTestPaper> {

    IPage<BmOjTestPaperDTO> page(@Param("query") BmOjTestPaperQuery query, Page<BmOjTestPaperDTO> build);

    BmOjTestPaperProblemDTO selectPaperProblemDetail(Long paperId);

    BmOjTpItemDetailVo selectPaperOperation(@Param("idList") List<Long> problemIdList);

    List<BmOjTpItemDetailVo> selectPaperSimple(@Param("idList") List<Long> problemIdList);

    int selectSumScoreById(Long paperId);

    IPage<BmOjTestPaperSelfVo> selectBySelf(@Param("studentId") Long studentId, @Param("query") BmOjHomeworkQuery query, Page<BmOjTestPaperSelfVo> build);

    List<BmOjHomeworkHomeVo> selectByTeacherId(Long teacherId);

    BmOjTestPaperProblemDTO selectPaperCategoryLabel(Long paperId);
}
