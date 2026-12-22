package com.mini.pc.service;

import com.mini.pojo.entity.pc.BmOjCase;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.model.dto.pc.BmOjCaseDTO;
import com.mini.pojo.model.edit.pc.BmOjCaseEdit;
import com.mini.pojo.model.request.pc.BmOjCaseDetailRequest;
import com.mini.pojo.model.vo.pc.BmOjCaseDetailVo;

import java.util.List;

/**
 * <p>
 * 测试用例表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
public interface BmOjCaseService extends IService<BmOjCase> {

    void batchSave(List<BmOjCase> bmOjCaseList);

    /**
     * 根据问题id查询测试用例
     */
    List<BmOjCaseDetailVo> selectByProblemIdLimit3(Long problemId);

    /**
     * 根据问题id查询测试用例
     */
    List<BmOjCaseDetailVo> selectByProblemId(Long problemId);

    /**
     * 根据问题id查询测试用例
     */
    List<BmOjCaseDTO> selectByProblemIdForDto(Long problemId);

    /**
     * 更新测试用例
     */
    void update(BmOjCaseEdit edit);

    /**
     * 添加测试用例
     */
    void add(BmOjCaseDetailRequest request);

    /**
     * 删除测试用例
     */
    void remove(Long caseId);

    /**
     * 根据问题id删除测试用例
     */
    void removeAllByProblemId(Long problemId);

}
