package com.mini.pc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmOjProblemExplain;
import com.mini.pojo.model.dto.pc.BmOjProblemExplainDTO;

import java.util.List;

/**
 * <p>
 * 题解表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-06-17
 */
public interface BmOjProblemExplainService extends IService<BmOjProblemExplain> {

    void add(BmOjProblemExplainDTO dto);

    BmOjProblemExplainDTO selectById(Long id);

    void update(BmOjProblemExplainDTO dto);

    void del(Long explainId);

    List<BmOjProblemExplainDTO> selectByProblemId(Long problemId);
}
