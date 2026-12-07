package com.example.tutormall.module.system.export.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * 订单导出模型
 * <p>时间在 SQL 里格式化好，避免 EasyExcel 直接处理 LocalDate / LocalTime。</p>
 */
@Data
@ColumnWidth(16)
public class OrderExportVO {

    @ExcelProperty("订单号")
    @ColumnWidth(24)
    private String orderNo;

    @ExcelProperty("学员")
    private String studentName;

    @ExcelProperty("学员年级")
    private String studentGrade;

    @ExcelProperty("家长")
    private String parentName;

    @ExcelProperty("联系电话")
    @ColumnWidth(14)
    private String contactPhone;

    @ExcelProperty("老师")
    private String teacherName;

    @ExcelProperty("就读高校")
    @ColumnWidth(20)
    private String teacherSchool;

    @ExcelProperty("课程")
    @ColumnWidth(24)
    private String courseName;

    @ExcelProperty("科目")
    @ColumnWidth(10)
    private String subjectName;

    @ExcelProperty("年级")
    @ColumnWidth(10)
    private String gradeName;

    @ExcelProperty("上课日期")
    @ColumnWidth(14)
    private String teachDate;

    @ExcelProperty("开始时间")
    @ColumnWidth(10)
    private String startTime;

    @ExcelProperty("结束时间")
    @ColumnWidth(10)
    private String endTime;

    @ExcelProperty("单价")
    @ColumnWidth(10)
    private String unitPrice;

    @ExcelProperty("实付金额")
    @ColumnWidth(12)
    private String payAmount;

    @ExcelProperty("平台抽成")
    @ColumnWidth(12)
    private String platformFee;

    @ExcelProperty("老师收入")
    @ColumnWidth(12)
    private String teacherIncome;

    @ExcelIgnore
    private Integer status;

    @ExcelProperty("订单状态")
    @ColumnWidth(14)
    private String statusDesc;

    @ExcelProperty("下单时间")
    @ColumnWidth(20)
    private String createTime;
}
