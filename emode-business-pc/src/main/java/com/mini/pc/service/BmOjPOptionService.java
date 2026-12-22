package com.mini.pc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmOjPOption;
import com.mini.pojo.model.edit.pc.BmOjPOptionEdit;
import com.mini.pojo.model.request.pc.BmOjOptionDetailRequest;
import com.mini.pojo.model.vo.pc.BmOjOptionDetailVo;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 单选、多选、判断选项表
 * 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
public interface BmOjPOptionService extends IService<BmOjPOption> {

    /**
     * 选项批量保存
     */
    void batchSave(List<BmOjPOption> bmOjPOptionList);

    /**
     * 根据问题id查询选项
     */
    List<BmOjOptionDetailVo> selectByProblemId(Long problemId);

    /**
     * 根据选项id删除选项
     */
    void remove(Long optionId);

    /**
     * 修改选项
     */
    void update(BmOjPOptionEdit edit);

    /**
     * 新增选项
     */
    long add(BmOjOptionDetailRequest request);

    /**
     * 根据问题id删除选项
     */
    void removeAllByProblemId(Long problemId);

    /**
     * 根据选项id列表查询选项
     **/
    Map<Long, BmOjPOption> selectBydIdListForMap(List<Long> optionIdList);

    /**
     * 根据选项id查询选项
     **/
    BmOjPOption selectById(Long id);

    /**
     * 根据问题id和选项id列表查询选项
     **/
    String selectByProblemIdAndOptionIdList(Long problemId, List<Long> inputList);
}
