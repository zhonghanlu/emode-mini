package com.mini.web.schedule;

import java.time.LocalDateTime;

import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.common.utils.wx.WxPayService;
import com.mini.common.utils.wx.model.WxBillDTO;
import com.mini.manager.service.BmWxBillService;
import com.mini.pojo.entity.operate.BmWxBill;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @author zhl
 * @create 2025/8/12 16:29
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmWxBillQuerySchedule {

    private final WxPayService wxPayService;

    private final BmWxBillService bmWxBillService;

    /**
     * 微信账单查询任务
     * 每天早上10:30执行
     * 仅可单机运行
     */
    @Scheduled(cron = "0 30 10 * * ?")
    public void billQuery() {
        // 1.申请交易账单下载链接
        // 获取前一天日期
        LocalDate queryDate = LocalDate.now().minusDays(1);
        WxBillDTO wxBillDTO = wxPayService.billQuery(String.valueOf(queryDate));
        // 账单为空表示前一天没有出账数据
        if (Objects.isNull(wxBillDTO)) {
            return;
        }
        // 2.下载账单文件
        String billCsvData = wxPayService.billDownload(wxBillDTO.getDownload_url());
        // 3.解析账单文件
        List<BmWxBill> bmWxBillList = parseBillContent(billCsvData);
        // 4.保存账单数据
        bmWxBillService.batchSave(bmWxBillList);
    }

    /**
     * 解析账单内容
     *
     * @param billContent 账单内容字符串
     * @return 解析后的账单数据
     */
    public List<BmWxBill> parseBillContent(String billContent) {
        List<BmWxBill> bmWxBillList = new ArrayList<>();

        // 定义日期时间格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        String[] lines = billContent.split("\n");
        boolean isSummary;

        for (String line : lines) {
            // 跳过首行 || 跳过汇总
            isSummary = line.contains("交易时间") || line.startsWith("总交易单数");

            if (!isSummary) {
                String[] fields = line.split(",");
                if (fields.length >= 26) {
                    BmWxBill bmWxBill = new BmWxBill();
                    bmWxBill.setId(IDGenerator.next());
                    bmWxBill.setTradeTime(LocalDateTime.parse(fields[0].replace("`", ""), formatter));
                    bmWxBill.setAppId(fields[1].replace("`", ""));
                    bmWxBill.setMchId(fields[2].replace("`", ""));
                    bmWxBill.setTransactionId(fields[5].replace("`", ""));
                    bmWxBill.setOutTradeNo(fields[6].replace("`", ""));
                    bmWxBill.setTradeState(fields[9].replace("`", ""));
                    bmWxBill.setProductName(fields[20].replace("`", ""));
                    bmWxBill.setTotalAmount(fields[24].replace("`", ""));
                    bmWxBill.setRefundAmount(fields[16].replace("`", ""));
                    bmWxBill.setCreateTime(LocalDateTime.now());
                    bmWxBillList.add(bmWxBill);
                }
            }
        }
        return bmWxBillList;
    }

}
