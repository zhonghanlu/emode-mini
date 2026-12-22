package com.mini.pc.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmOjTestPaper;
import com.mini.pojo.model.dto.pc.BmOjTestPaperDTO;
import com.mini.pojo.model.dto.pc.BmOjTestPaperProblemDTO;
import com.mini.pojo.model.edit.pc.BmOjTestPaperEdit;
import com.mini.pojo.model.query.pc.BmOjHomeworkQuery;
import com.mini.pojo.model.query.pc.BmOjTestPaperQuery;
import com.mini.pojo.model.vo.operate.BmOjHomeworkHomeVo;
import com.mini.pojo.model.vo.pc.BmOjTestPaperSelfVo;
import com.mini.pojo.model.vo.pc.BmOjTpItemDetailVo;

import java.util.List;

/**
 * <p>
 * 试卷表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
public interface BmOjTestPaperService extends IService<BmOjTestPaper> {

    /**
     * 添加试卷
     */
    void add(BmOjTestPaperDTO bmOjTestPaperDTO);

    /**
     * 分页查询试卷
     */
    IPage<BmOjTestPaperDTO> selectPage(BmOjTestPaperQuery query);

    /**
     * 更新试卷
     */
    void update(BmOjTestPaperEdit edit);

    /**
     * 删除试卷
     */
    void del(Long paperId);

    /**
     * 获取试卷详情
     */
    BmOjTestPaperProblemDTO selectPaperProblemDetail(Long paperId);

    /**
     * 获取试卷详情 操作题
     */
    BmOjTpItemDetailVo selectPaperOperation(List<Long> problemIdList);

    /**
     * 获取试卷详情 简单题
     */
    List<BmOjTpItemDetailVo> selectPaperSimple(List<Long> problemIdList);

    /**
     * 获取试卷详情
     */
    BmOjTestPaperDTO selectById(Long paperId);

    /**
     * 获取试卷总分
     */
    int selectSumScoreById(Long paperId);

    /**
     * 获取试卷详情
     */
    IPage<BmOjTestPaperSelfVo> selectBySelf(Long studentId, BmOjHomeworkQuery query);

    /**
     * 获取作业数量
     */
    Integer selectWorkCount();

    /**
     * 获取作业列表 10条
     */
    List<BmOjHomeworkHomeVo> selectByTeacherId(Long teacherId);
}
