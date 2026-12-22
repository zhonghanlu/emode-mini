package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.LastSql;
import com.mini.common.enums.number.Delete;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.manager.mapper.BmStuScoreMapper;
import com.mini.manager.service.BmStuScoreService;
import com.mini.pojo.entity.course.BmStuScore;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 学生积分表
 * 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2026-03-17
 */
@Service
@RequiredArgsConstructor
public class BmStuScoreServiceImpl extends ServiceImpl<BmStuScoreMapper, BmStuScore> implements BmStuScoreService {

    private final BmStuScoreMapper bmStuScoreMapper;

    @Override
    public int batchUpdateScore(List<Long> stuIdList, Long score) {
        if (CollectionUtils.isEmpty(stuIdList)) {
            return -1;
        }
        // 1.查询此批学生是否为第一次积分
        LambdaQueryWrapper<BmStuScore> queryWrapper = Wrappers.lambdaQuery(BmStuScore.class);
        queryWrapper.in(BmStuScore::getStuId, stuIdList)
                .eq(BmStuScore::getDelFlag, Delete.NO);
        List<BmStuScore> bmStuScoreList = bmStuScoreMapper.selectList(queryWrapper);
        List<Long> stuIdListDb = bmStuScoreList.stream().map(BmStuScore::getStuId).collect(Collectors.toList());

        // 2.针对第一次积分的学生进行新增
        if (bmStuScoreList.size() != stuIdList.size()) {
            // 取不存在库内的学生 id 数据
            List<Long> toAppendStuIdList = new ArrayList<>(CollectionUtils.subtract(stuIdList, stuIdListDb));
            List<BmStuScore> bmStuScoreListEntityList = new ArrayList<>();
            toAppendStuIdList.forEach(item -> {
                BmStuScore bmStuScore = new BmStuScore();
                bmStuScore.setId(IDGenerator.next());
                bmStuScore.setStuId(item);
                bmStuScore.setScore(score);
                bmStuScore.setDelFlag(Delete.NO);
                bmStuScoreListEntityList.add(bmStuScore);
            });
            bmStuScoreMapper.batchInsert(bmStuScoreListEntityList);
        }

        // 3.针对非第一次积分的学生进行批量修改
        if (CollectionUtils.isEmpty(stuIdListDb)) {
            return 1;
        }
        LambdaUpdateWrapper<BmStuScore> updateWrapper = Wrappers.lambdaUpdate(BmStuScore.class);
        updateWrapper.in(BmStuScore::getStuId, stuIdListDb)
                .eq(BmStuScore::getDelFlag, Delete.NO)
                .setSql("score = score + {0}", score);
        return baseMapper.update(updateWrapper);
    }

    @Override
    public long selectUserScore(Long studentId) {
        LambdaQueryWrapper<BmStuScore> queryWrapper = Wrappers.lambdaQuery(BmStuScore.class);
        queryWrapper.eq(BmStuScore::getStuId, studentId)
                .eq(BmStuScore::getDelFlag, Delete.NO)
                .last(LastSql.LIMIT_ONE);
        BmStuScore bmStuScore = baseMapper.selectOne(queryWrapper);
        if (Objects.isNull(bmStuScore)) {
            return 0L;
        }
        return bmStuScore.getScore();
    }
}
