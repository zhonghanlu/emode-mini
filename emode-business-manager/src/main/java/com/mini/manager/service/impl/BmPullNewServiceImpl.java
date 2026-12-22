package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.enums.number.Delete;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.mybatis.CommonMybatisUtil;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.common.utils.webmvc.PageQuery;
import com.mini.manager.mapper.BmPullNewMapper;
import com.mini.manager.service.BmPullNewService;
import com.mini.pojo.entity.operate.BmPullNew;
import com.mini.pojo.mapper.operate.BmPullNewStructMapper;
import com.mini.pojo.model.dto.operate.BmPullNewDTO;
import com.mini.pojo.model.dto.org.BmPatriarchDTO;
import com.mini.pojo.model.query.operate.BmPullNewQuery;
import com.mini.pojo.model.vo.business.BmPullNewSelfItemVo;
import com.mini.pojo.model.vo.business.BmPullNewSelfVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * <p>
 * 拉新统一汇总表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2024-12-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BmPullNewServiceImpl extends ServiceImpl<BmPullNewMapper, BmPullNew> implements BmPullNewService {

    private final BmPullNewMapper bmPullNewMapper;

    @Override
    public void add(BmPullNewDTO dto) {
        BmPullNew bmPullNew = BmPullNewStructMapper.INSTANCE.dto2Entity(dto);

        bmPullNew.setId(IDGenerator.next());
        bmPullNew.setDelFlag(Delete.NO);

        int b2 = bmPullNewMapper.insert(bmPullNew);

        if (b2 <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }
    }

    @Override
    public void del(long id) {
        if (id <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "参数异常，id：" + id);
        }

        BmPullNew bmPullNew = CommonMybatisUtil.getById(id, bmPullNewMapper);

        if (Objects.isNull(bmPullNew)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前待删除数据不存在");
        }

        bmPullNew.setDelFlag(Delete.YES);
        int b = bmPullNewMapper.updateById(bmPullNew);

        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    @Override
    public void update(BmPullNewDTO dto) {
        // 校验数据是否存在
        boolean b = CommonMybatisUtil.isExistById(dto.getId(), bmPullNewMapper);

        if (!b) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前待修改数据不存在");
        }

        BmPullNew bmPullNew = BmPullNewStructMapper.INSTANCE.dto2Entity(dto);

        int b1 = bmPullNewMapper.updateById(bmPullNew);

        if (b1 <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新失败");
        }
    }

    @Override
    public BmPullNewDTO selectById(long id) {
        return BmPullNewStructMapper.INSTANCE.entity2Dto(CommonMybatisUtil.getById(id, bmPullNewMapper));
    }

    @Override
    public IPage<BmPullNewDTO> page(BmPullNewQuery query) {
        return bmPullNewMapper.page(query, query.build());
    }

    /**
     * @param invitationPatriarchDTO 邀请码持有者
     * @param bmPatriarchDTO         被邀请人信息
     * @param i                      邀请奖励金额
     * @param reason                 奖励原因
     */
    @Override
    public void bindInvitation(BmPatriarchDTO invitationPatriarchDTO, BmPatriarchDTO bmPatriarchDTO, int i, String reason) {
        BmPullNew bmPullNew = new BmPullNew();
        bmPullNew.setId(IDGenerator.next());
        bmPullNew.setSourcePatriarchId(invitationPatriarchDTO.getId());
        bmPullNew.setSourcePatriarchName(invitationPatriarchDTO.getPatName());
        bmPullNew.setInvitationCode(invitationPatriarchDTO.getInvitationCode());
        bmPullNew.setNewPatriarchId(bmPatriarchDTO.getId());
        bmPullNew.setNewPatriarchName(bmPatriarchDTO.getPatName());
        bmPullNew.setReward(i);
        bmPullNew.setReason(reason);
        bmPullNew.setDelFlag(Delete.NO);
        int a = bmPullNewMapper.insert(bmPullNew);
        if (a <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }
    }

    /**
     * @param invitationId 邀请人id
     * @param newId        被邀请人id
     * @param i            奖励金额
     * @param reason       奖励原因
     */
    @Override
    public void updateInvitation(Long invitationId, Long newId, int i, String reason) {
        LambdaQueryWrapper<BmPullNew> queryWrapper = Wrappers.lambdaQuery(BmPullNew.class);
        queryWrapper.eq(BmPullNew::getSourcePatriarchId, invitationId)
                .eq(BmPullNew::getNewPatriarchId, newId)
                .eq(BmPullNew::getDelFlag, Delete.NO);
        BmPullNew bmPullNew = bmPullNewMapper.selectOne(queryWrapper);
        if (Objects.isNull(bmPullNew)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前数据不存在");
        }

        bmPullNew.setReward(i);
        bmPullNew.setReason(reason);
        int a = bmPullNewMapper.updateById(bmPullNew);
        if (a <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新失败");
        }
    }

    @Override
    public BmPullNewDTO selectByNewId(Long id) {
        LambdaQueryWrapper<BmPullNew> queryWrapper = Wrappers.lambdaQuery(BmPullNew.class);
        queryWrapper.eq(BmPullNew::getNewPatriarchId, id)
                .eq(BmPullNew::getDelFlag, Delete.NO)
                .last(LastSql.LIMIT_ONE);
        return BmPullNewStructMapper.INSTANCE.entity2Dto(bmPullNewMapper.selectOne(queryWrapper));
    }

    @Override
    public IPage<BmPullNewSelfItemVo> pullNewPage(Long patriarchId, PageQuery query) {
        return bmPullNewMapper.pullNewPage(patriarchId, query.build());
    }

    @Override
    public BmPullNewSelfVo pullNewTotal(Long patriarchId) {
        return bmPullNewMapper.pullNewTotal(patriarchId);
    }
}
