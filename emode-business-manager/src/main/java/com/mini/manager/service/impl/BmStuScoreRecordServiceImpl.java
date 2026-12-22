package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.enums.number.Delete;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.manager.mapper.BmStuScoreRecordMapper;
import com.mini.manager.service.BmStuScoreRecordService;
import com.mini.pojo.entity.course.BmStuScoreRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 学生积分记录表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2026-03-17
 */
@Service
@RequiredArgsConstructor
public class BmStuScoreRecordServiceImpl extends ServiceImpl<BmStuScoreRecordMapper, BmStuScoreRecord> implements BmStuScoreRecordService {

    private final BmStuScoreRecordMapper bmStuScoreRecordMapper;

    @Override
    public int batchInsertScore(List<Long> stuIdList, String reason, Long score) {
        if (CollectionUtils.isEmpty(stuIdList)) {
            return -1;
        }

        List<BmStuScoreRecord> bmStuScoreRecordList = new ArrayList<>();
        stuIdList.forEach(item -> {
            BmStuScoreRecord bmStuScoreRecord = new BmStuScoreRecord();
            bmStuScoreRecord.setId(IDGenerator.next());
            bmStuScoreRecord.setStuId(item);
            bmStuScoreRecord.setScoreVariable(score);
            bmStuScoreRecord.setReason(reason);
            bmStuScoreRecord.setDelFlag(Delete.NO);
            bmStuScoreRecordList.add(bmStuScoreRecord);
        });
        return bmStuScoreRecordMapper.batchInsert(bmStuScoreRecordList);
    }
}
