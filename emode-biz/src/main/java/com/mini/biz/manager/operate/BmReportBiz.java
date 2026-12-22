package com.mini.biz.manager.operate;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.manager.service.BmStuClassHourService;
import com.mini.pojo.model.query.operate.BmClassHourReportQuery;
import com.mini.pojo.model.vo.operate.BmClassHourReportDetailVo;
import com.mini.pojo.model.vo.operate.BmClassHourReportVo;
import com.mini.pojo.model.vo.operate.BmHomeCountVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author zhl
 * @create 2025/8/11 16:15
 */
@Component
@RequiredArgsConstructor
public class BmReportBiz {

    private final BmStuClassHourService bmStuClassHourService;

    /**
     * 课时报告分页查询
     *
     * @param query 查询条件
     * @return 分页结果
     */
    public BmClassHourReportVo page(BmClassHourReportQuery query) {
        BmClassHourReportVo bmClassHourReportVo = new BmClassHourReportVo();

        BmHomeCountVo homeCountVo = bmStuClassHourService.classHourCount();
        // 总课时
        bmClassHourReportVo.setClassHourCountSum(homeCountVo.getClassHour());
        // 已完成课时
        bmClassHourReportVo.setClassHourCountConsume(homeCountVo.getClassHourConsume());
        // 未完成课时
        bmClassHourReportVo.setClassHourCountUnexpensed(homeCountVo.getClassHour() - homeCountVo.getClassHourConsume());

        // 课时消耗记录 以课程为单位
        IPage<BmClassHourReportDetailVo> bmClassHourReportDetailVoIPage = bmStuClassHourService.classHourPageForReport(query);
        bmClassHourReportVo.setPage(bmClassHourReportDetailVoIPage);
        return bmClassHourReportVo;
    }
}
