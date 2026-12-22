package com.mini.pc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmOjOperation;
import com.mini.pojo.model.dto.pc.BmOjOperationDTO;
import com.mini.pojo.model.vo.pc.BmOjOperationVo;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 编程题目详情 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
public interface BmOjOperationService extends IService<BmOjOperation> {

    void add(BmOjOperationDTO bmOjOperationDTO);

    /**
     * 根据问题id查询操作题目的详细信息
     */
    BmOjOperationVo selectByProblemId(Long problemId);

    /**
     * 更新操作题目的详细信息
     */
    void update(BmOjOperationDTO bmOjOperationDTO);

    /**
     * 根据问题id删除操作题目的详细信息
     */
    void removeAllByProblemId(Long problemId);

    /**
     * 批量保存操作题目的详细信息
     */
    void batchSave(List<BmOjOperationDTO> bmOjOperationDTOList);

    /**
     * 根据问题id集合查询 操作集合
     */
    Map<Long, BmOjOperation> selectOperationByProblemIdList(List<Long> opertaionProblemIdList);
}
