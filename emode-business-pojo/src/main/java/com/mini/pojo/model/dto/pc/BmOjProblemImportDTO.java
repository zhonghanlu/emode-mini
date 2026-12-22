package com.mini.pojo.model.dto.pc;

import cn.idev.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/12/10 16:00
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjProblemImportDTO {

    @ExcelProperty(value = "问题描述")
    private String problemDescription;

    @ExcelProperty(value = "问题得分")
    private Integer problemScore;

    @ExcelProperty(value = "问题难易等级")
    private Integer problemLevel;

    @ExcelProperty(value = "问题标题")
    private String title;

    @ExcelProperty(value = "内存限制")
    private Integer memoryLimit;

    @ExcelProperty(value = "时间限制")
    private Integer timeLimit;

    @ExcelProperty(value = "输入")
    private String input;

    @ExcelProperty(value = "输出")
    private String output;

    @ExcelProperty(value = "样例输入")
    private String exampleInput;

    @ExcelProperty(value = "样例输出")
    private String exampleOutput;

    @ExcelProperty(value = "测试用例输入1")
    private String caseInput1;

    @ExcelProperty(value = "测试用例输出1")
    private String caseOutput1;

    @ExcelProperty(value = "测试用例输入2")
    private String caseInput2;

    @ExcelProperty(value = "测试用例输出2")
    private String caseOutput2;
}
