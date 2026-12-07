package com.example.tutormall.module.stat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "看板图表数据")
public class DashboardChartsVO implements Serializable {

    @Schema(description = "日期轴")
    private List<String> dates;

    @Schema(description = "每日订单数")
    private List<Long> orderCounts;

    @Schema(description = "每日成交额")
    private List<BigDecimal> gmv;

    @Schema(description = "每日新增家长数")
    private List<Long> newParents;

    @Schema(description = "科目分布")
    private List<NameValue> subjectDistribution;

    @Schema(description = "订单状态分布")
    private List<NameValue> statusDistribution;

    @Schema(description = "老师成交排行")
    private List<NameValue> topTeachers;

    @Data
    @Schema(description = "图表名值对")
    public static class NameValue implements Serializable {
        private String name;
        private Long count;
        private BigDecimal amount;

        public NameValue(String name, Long count, BigDecimal amount) {
            this.name = name;
            this.count = count;
            this.amount = amount;
        }
    }
}
