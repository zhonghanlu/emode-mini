package com.mini.pc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmOjTpLabel;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 试卷标签关系表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-05-19
 */
public interface BmOjTpLabelService extends IService<BmOjTpLabel> {

    /**
     * 批量保存
     */
    void batchSave(List<BmOjTpLabel> bmOjTpLabelList);

    /**
     * 根据试卷id查询试卷标签
     */
    Map<Long, List<BmOjTpLabel>> selectByTpIdList(List<Long> tpIdList);

    /**
     * 删除 根据试卷id
     */
    void delByTpId(Long paperId);
}
