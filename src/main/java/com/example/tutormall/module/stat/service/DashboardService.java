package com.example.tutormall.module.stat.service;

import com.example.tutormall.common.enums.OrderStatusEnum;
import com.example.tutormall.module.stat.vo.DashboardChartsVO;
import com.example.tutormall.module.stat.vo.DashboardOverviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 看板统计服务
 * <p>实时聚合 SQL 直接取数，适合毕设数据量；P3 若要做预聚合，
 * 只需把「历史区间」换成 teacher_stat_daily，当日仍走实时查询（Lambda 简化版）。</p>
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final JdbcTemplate jdbcTemplate;

    public DashboardOverviewVO overview() {
        DashboardOverviewVO vo = new DashboardOverviewVO();
        vo.setParentCount(count("SELECT COUNT(*) FROM sys_user WHERE deleted = 0 AND user_type = 1"));
        vo.setStudentCount(count("SELECT COUNT(*) FROM student_profile WHERE deleted = 0 AND status = 1"));
        vo.setTeacherCount(count("SELECT COUNT(*) FROM teacher_profile "
                + "WHERE deleted = 0 AND audit_status = 1 AND status = 1"));
        vo.setPendingAuditCount(count("SELECT COUNT(*) FROM teacher_profile "
                + "WHERE deleted = 0 AND audit_status = 0 AND submit_time IS NOT NULL"));
        vo.setOrderCount(count("SELECT COUNT(*) FROM booking_order WHERE deleted = 0"));
        vo.setTodayOrderCount(count(
                "SELECT COUNT(*) FROM booking_order WHERE deleted = 0 AND DATE(create_time) = CURDATE()"));
        vo.setGmv(amount("SELECT IFNULL(SUM(pay_amount), 0) FROM booking_order "
                + "WHERE deleted = 0 AND status IN (20, 25, 30, 40, 50)"));
        vo.setPlatformFee(amount("SELECT IFNULL(SUM(platform_fee), 0) FROM booking_order "
                + "WHERE deleted = 0 AND status = 50"));
        return vo;
    }

    /**
     * 图表数据：近 N 天的订单/成交趋势、科目与状态分布、老师排行
     */
    public DashboardChartsVO charts(int days) {
        int range = Math.min(Math.max(days, 7), 90);
        LocalDate startDate = LocalDate.now().minusDays(range - 1L);

        DashboardChartsVO vo = new DashboardChartsVO();
        vo.setDates(buildDateAxis(range));
        vo.setOrderCounts(fillDaily(vo.getDates(), "SELECT DATE_FORMAT(create_time,'%Y-%m-%d') d, "
                + "COUNT(*) c FROM booking_order WHERE deleted = 0 AND create_time >= ? GROUP BY d", startDate));
        vo.setNewParents(fillDaily(vo.getDates(), "SELECT DATE_FORMAT(create_time,'%Y-%m-%d') d, "
                + "COUNT(*) c FROM sys_user WHERE deleted = 0 AND user_type = 1 AND create_time >= ? GROUP BY d",
                startDate));
        vo.setGmv(fillDailyAmount(vo.getDates(), "SELECT DATE_FORMAT(create_time,'%Y-%m-%d') d, "
                + "IFNULL(SUM(pay_amount),0) g FROM booking_order WHERE deleted = 0 "
                + "AND status IN (20,25,30,40,50) AND create_time >= ? GROUP BY d", startDate));

        vo.setSubjectDistribution(jdbcTemplate.query(
                "SELECT IFNULL(s.subject_name,'未分类') name, COUNT(*) c FROM booking_order o "
                        + "LEFT JOIN sys_subject s ON s.id = o.subject_id AND s.deleted = 0 "
                        + "WHERE o.deleted = 0 AND o.create_time >= ? GROUP BY s.id ORDER BY c DESC",
                (rs, rowNum) -> new DashboardChartsVO.NameValue(
                        rs.getString("name"), rs.getLong("c"), BigDecimal.ZERO), startDate));

        vo.setStatusDistribution(jdbcTemplate.query(
                "SELECT status st, COUNT(*) c FROM booking_order WHERE deleted = 0 GROUP BY status",
                (rs, rowNum) -> new DashboardChartsVO.NameValue(
                        OrderStatusEnum.descOf(rs.getInt("st")), rs.getLong("c"), BigDecimal.ZERO)));

        vo.setTopTeachers(jdbcTemplate.query(
                "SELECT tp.real_name name, COUNT(*) c, IFNULL(SUM(o.teacher_income),0) amt "
                        + "FROM booking_order o JOIN teacher_profile tp ON tp.id = o.teacher_id "
                        + "WHERE o.deleted = 0 AND o.status = 50 GROUP BY tp.id "
                        + "ORDER BY amt DESC, c DESC LIMIT 10",
                (rs, rowNum) -> new DashboardChartsVO.NameValue(
                        rs.getString("name"), rs.getLong("c"), rs.getBigDecimal("amt"))));

        return vo;
    }

    // ------------------------------------------------------------------

    private List<String> buildDateAxis(int range) {
        List<String> dates = new ArrayList<>(range);
        LocalDate today = LocalDate.now();
        for (int i = range - 1; i >= 0; i--) {
            dates.add(today.minusDays(i).format(DAY));
        }
        return dates;
    }

    /**
     * 把按天分组的结果补齐成连续日期轴，缺失日期填 0
     */
    private List<Long> fillDaily(List<String> dates, String sql, LocalDate startDate) {
        Map<String, Long> map = new HashMap<>();
        jdbcTemplate.query(sql, rs -> {
            map.put(rs.getString("d"), rs.getLong("c"));
        }, startDate);
        List<Long> values = new ArrayList<>(dates.size());
        for (String date : dates) {
            values.add(map.getOrDefault(date, 0L));
        }
        return values;
    }

    private List<BigDecimal> fillDailyAmount(List<String> dates, String sql, LocalDate startDate) {
        Map<String, BigDecimal> map = new HashMap<>();
        jdbcTemplate.query(sql, rs -> {
            map.put(rs.getString("d"), rs.getBigDecimal("g"));
        }, startDate);
        List<BigDecimal> values = new ArrayList<>(dates.size());
        for (String date : dates) {
            values.add(map.getOrDefault(date, BigDecimal.ZERO));
        }
        return values;
    }

    private Long count(String sql) {
        Long value = jdbcTemplate.queryForObject(sql, Long.class);
        return value == null ? 0L : value;
    }

    private BigDecimal amount(String sql) {
        BigDecimal value = jdbcTemplate.queryForObject(sql, BigDecimal.class);
        return value == null ? BigDecimal.ZERO : value;
    }
}
