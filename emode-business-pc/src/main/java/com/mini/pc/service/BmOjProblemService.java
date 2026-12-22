package com.mini.pc.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmOjProblem;
import com.mini.pojo.model.dto.pc.BmOjProblemDTO;
import com.mini.pojo.model.query.pc.BmOjProblemQuery;
import com.mini.pojo.model.vo.pc.BmOjProblemLabelVo;

import java.util.List;

/**
 * <p>
 * 问题表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
public interface BmOjProblemService extends IService<BmOjProblem> {

    /**
     * 添加问题
     */
    void add(BmOjProblemDTO bmOjProblemDTO);

    /**
     * 分页查询
     */
    IPage<BmOjProblemLabelVo> selectPage(BmOjProblemQuery query);

    /**
     * 分页 根据问题id集合查询 为分页返回 VO
     */
    List<BmOjProblemLabelVo> selectByProblemIdList(List<Long> problemIdList);

    /**
     * 根据问题id集合查询 返回DTO
     */
    List<BmOjProblemDTO> selectByIdList(List<Long> problemIdList);

    /**
     * 根据问题id查询
     */
    BmOjProblemDTO selectById(Long problemId);

    /**
     * 修改问题
     */
    void update(BmOjProblemDTO bmOjProblemDTO);

    /**
     * 删除问题
     */
    void del(Long problemId);

    /**
     * 批量保存 谨慎调用
     */
    void batchSave(List<BmOjProblemDTO> bmOjProblemDTOList);

    /**
     * 查询最大问题编号
     */
    long selectMaxProblemNo();

    /**
     * 查询问题数量
     */
    long selectProblemCount();
}
