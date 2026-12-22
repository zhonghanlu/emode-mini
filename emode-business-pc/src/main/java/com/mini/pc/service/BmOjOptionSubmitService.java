package com.mini.pc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmOjOptionSubmit;
import com.mini.pojo.model.dto.pc.BmOjOptionSubmitDTO;
import com.mini.pojo.model.dto.pc.BmOjSubmitPaperOptionDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 学生选择题提交记录表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-05-09
 */
public interface BmOjOptionSubmitService extends IService<BmOjOptionSubmit> {

    void add(BmOjOptionSubmitDTO bmOjOptionSubmitDTO);

    /**
     * 根据提交id查询
     * @param submitId 提交id
     * @return 提交记录
     */
    BmOjOptionSubmitDTO selectBySubmitId(Long submitId);

    /**
     * 试卷提交记录详情
     */
    List<BmOjSubmitPaperOptionDTO> submitPaperOptionData(Long onlyRelationId, Long paperId, LocalDateTime createTime);
}
