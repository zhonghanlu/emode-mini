package com.mini.pc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.pc.mapper.BmOjUserMapper;
import com.mini.pc.service.BmOjUserService;
import com.mini.pojo.entity.pc.BmUserOj;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 学生OJ账户表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-04-24
 */
@Service
@RequiredArgsConstructor
public class BmOjUserServiceImpl extends ServiceImpl<BmOjUserMapper, BmUserOj> implements BmOjUserService {

    private final BmOjUserMapper bmOjUserMapper;

    @Override
    public BmUserOj selectByUserId(Long id) {
        LambdaQueryWrapper<BmUserOj> wrapper = Wrappers.lambdaQuery(BmUserOj.class);
        wrapper.eq(BmUserOj::getUserId, id)
                .last(LastSql.LIMIT_ONE);
        return bmOjUserMapper.selectOne(wrapper);
    }

    @Override
    public void batchSave(List<BmUserOj> bmUserOjList) {
        boolean b = saveBatch(bmUserOjList);
        if (!b) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "批量新增失败");
        }
    }

    @Override
    public BmUserOj selectByStuId(long id) {
        LambdaQueryWrapper<BmUserOj> wrapper = Wrappers.lambdaQuery(BmUserOj.class);
        wrapper.eq(BmUserOj::getStuId, id)
                .last(LastSql.LIMIT_ONE);
        return bmOjUserMapper.selectOne(wrapper);
    }
}
