package com.mini.manager.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.common.utils.webmvc.PageQuery;
import com.mini.pojo.entity.operate.BmPullNew;
import com.mini.pojo.model.dto.operate.BmPullNewDTO;
import com.mini.pojo.model.dto.org.BmPatriarchDTO;
import com.mini.pojo.model.query.operate.BmPullNewQuery;
import com.mini.pojo.model.vo.business.BmPullNewSelfItemVo;
import com.mini.pojo.model.vo.business.BmPullNewSelfVo;

/**
 * <p>
 * 拉新统一汇总表 服务类
 * </p>
 *
 * @author zhl
 * @since 2024-12-05
 */
public interface BmPullNewService extends IService<BmPullNew> {

    /**
     * 增
     */
    void add(BmPullNewDTO dto);

    /**
     * 删
     */
    void del(long id);

    /**
     * 改
     */
    void update(BmPullNewDTO dto);

    /**
     * 查
     */
    BmPullNewDTO selectById(long id);

    /**
     * 查分页
     */
    IPage<BmPullNewDTO> page(BmPullNewQuery query);

    /**
     * 绑定邀请人
     */
    void bindInvitation(BmPatriarchDTO invitationPatriarchDTO, BmPatriarchDTO bmPatriarchDTO, int i, String reason);

    /**
     * 修改 邀请金额
     */
    void updateInvitation(Long invitationId, Long newId, int i, String reason);

    /**
     * 查 根据新id  被拉新人id，查询拉新人的id
     */
    BmPullNewDTO selectByNewId(Long id);

    /**
     * 查 分页
     */
    IPage<BmPullNewSelfItemVo> pullNewPage(Long patriarchId, PageQuery query);

    /**
     * 查 拉新总量
     */
    BmPullNewSelfVo pullNewTotal(Long patriarchId);
}
