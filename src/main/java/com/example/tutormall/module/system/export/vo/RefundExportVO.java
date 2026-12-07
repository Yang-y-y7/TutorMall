package com.example.tutormall.module.system.export.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * 退款单导出模型
 */
@Data
@ColumnWidth(16)
public class RefundExportVO {

    @ExcelProperty("退款单号")
    @ColumnWidth(24)
    private String refundNo;

    @ExcelProperty("订单号")
    @ColumnWidth(24)
    private String orderNo;

    @ExcelProperty("家长")
    private String parentName;

    @ExcelProperty("老师")
    private String teacherName;

    @ExcelProperty("上课信息")
    @ColumnWidth(30)
    private String orderSummary;

    @ExcelProperty("退款金额")
    @ColumnWidth(12)
    private String refundAmount;

    @ExcelProperty("违约金")
    @ColumnWidth(12)
    private String penaltyAmount;

    @ExcelIgnore
    private Integer refundType;

    @ExcelProperty("退款类型")
    @ColumnWidth(14)
    private String refundTypeDesc;

    @ExcelProperty("原因")
    @ColumnWidth(30)
    private String reason;

    @ExcelIgnore
    private Integer status;

    @ExcelProperty("状态")
    @ColumnWidth(12)
    private String statusDesc;

    @ExcelProperty("申请时间")
    @ColumnWidth(20)
    private String createTime;

    @ExcelProperty("审核时间")
    @ColumnWidth(20)
    private String auditTime;

    @ExcelProperty("审核意见")
    @ColumnWidth(30)
    private String auditRemark;
}
