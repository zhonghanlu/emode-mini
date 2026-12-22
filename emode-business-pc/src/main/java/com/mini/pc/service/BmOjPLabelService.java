package com.mini.pc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmOjPLabel;
import com.mini.pojo.model.vo.pc.BmOjLabelSimpleVo;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/21 10:32
 */
public interface BmOjPLabelService extends IService<BmOjPLabel> {

    /**
     * 批量保存
     */
    void batchSave(List<BmOjPLabel> bmOjPLabelList);

    /**
     * 根据问题id删除所有标签
     */
    void removeAllByProblemId(Long problemId);

    /**
     * 根据问题id查询所有标签
     */
    List<BmOjLabelSimpleVo> selectByProblemId(Long problemId);
}
