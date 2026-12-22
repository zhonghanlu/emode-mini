package com.mini.pc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmOjStuPaperTemp;
import com.mini.pojo.model.dto.pc.BmOjStuPaperTempDTO;

import java.util.List;

/**
 * <p>
 * 用户试卷草稿表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-05-12
 */
public interface BmOjStuPaperTempService extends IService<BmOjStuPaperTemp> {

    /**
     * 保存
     */
    void saveTemp(List<BmOjStuPaperTempDTO> dtoList);

    /**
     * 修改
     */
    void updateTemp(List<BmOjStuPaperTempDTO> dtoList);

    /**
     * 根据试卷id和用户id查询
     */
    List<BmOjStuPaperTempDTO> selectByPaperId(Long onlyRelationId, Long paperId, Long studentId);

    /**
     * 根据onlyRelationId删除
     */
    void delByOnlyRelationId(Long onlyRelationId, Long paperId, Long studentId);
}
