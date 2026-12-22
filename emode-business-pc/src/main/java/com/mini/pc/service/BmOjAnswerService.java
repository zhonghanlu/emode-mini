package com.mini.pc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmOjAnswer;
import com.mini.pojo.model.dto.pc.BmOjAnswerDTO;
import com.mini.pojo.model.edit.pc.BmOjAnswerEdit;
import com.mini.pojo.model.request.pc.BmOjAnswerRequest;
import com.mini.pojo.model.vo.pc.BmOjAnswerDetailVo;

import java.util.List;

/**
 * <p>
 * 单选、多选、判断答案表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
public interface BmOjAnswerService extends IService<BmOjAnswer> {

    /**
     * 答案批量信泽
     */
    void batchSave(List<BmOjAnswer> bmOjAnswerList);

    /**
     * 根据问题id查询答案
     */
    List<BmOjAnswerDetailVo> selectByProblemId(Long problemId);

    /**
     * 删除答案
     */
    void remove(Long answerId);

    /**
     * 修改答案
     */
    void update(BmOjAnswerEdit edit);

    /**
     * 新增答案
     */
    void add(BmOjAnswerRequest request);

    /**
     * 根据问题id删除答案
     */
    void removeAllByProblemId(Long problemId);

    /**
     * 根据问题id查询答案
     */
    List<BmOjAnswerDTO> selectByProblemIdForDto(Long problemId);

    /**
     * 根据问题id列表查询答案
     */
    List<BmOjAnswerDTO> selectByProblemIdList(List<Long> problemIdList);

    /**
     * 根据答案id列表查询答案内容并用逗号隔开
     */
    String selectByAnswerOptionIdList(List<Long> answerOptionIdList);
}
