package com.mini.pc.service;

import com.mini.pojo.entity.pc.BmOjTpItem;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 试卷从表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
public interface BmOjTpItemService extends IService<BmOjTpItem> {

    /**
     * 批量新增数据
     */
    void batchSave(List<BmOjTpItem> bmOjTpItemList);

    /**
     * 根据试卷id删除所有关联数据
     */
    void delByPaperId(Long paperId);

    /**
     * 根据试卷id和问题id删除关联数据
     */
    void delByPaperIdAndProblemId(Long paperId, Long problemId);

    /**
     * 根据试卷id查询关联数据
     */
    List<BmOjTpItem> selectByPaperId(Long paperId);

    /**
     * 根据试卷id和问题id查询关联数据
     */
    boolean selectProblemExistByPIdAndPId(Long paperId,Long problemId);
}
