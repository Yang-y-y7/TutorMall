package com.example.tutormall.module.order;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.tutormall.common.enums.RefundStatusEnum;
import com.example.tutormall.module.order.entity.RefundRecord;
import com.example.tutormall.module.order.mapper.RefundRecordMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 退款单并发护栏：
 * 1) uk_active_order 生成列唯一索引 —— 同一订单同时只能有一条活跃退款单
 * 2) casAudit 以原状态为条件 —— 第二次审核影响行数为 0
 */
@SpringBootTest
class RefundGuardTest {

    private static final Long ORDER_ID = 99000101L;

    @Autowired
    private RefundRecordMapper refundMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** 物理删除，避免逻辑删除的历史单撞 uk_refund_no */
    @AfterEach
    void cleanUp() {
        jdbcTemplate.update("DELETE FROM refund_record WHERE order_id = ?", ORDER_ID);
    }

    private String uniqueNo(String prefix) {
        return prefix + "-" + System.nanoTime();
    }

    private RefundRecord build(String refundNo, int status) {
        RefundRecord r = new RefundRecord();
        r.setRefundNo(refundNo);
        r.setOrderId(ORDER_ID);
        r.setOrderNo("TEST-ORDER");
        r.setApplyUserId(1L);
        r.setRefundAmount(new BigDecimal("10.00"));
        r.setPenaltyAmount(BigDecimal.ZERO);
        r.setRefundType(1);
        r.setStatus(status);
        return r;
    }

    @Test
    @DisplayName("同一订单并发提交退款，只允许一条活跃退款单落库")
    void concurrentApplyOnlyOneWins() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(2);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger duplicated = new AtomicInteger();

        for (int i = 0; i < 2; i++) {
            final String no = "CONC-" + i + "-" + System.nanoTime();
            new Thread(() -> {
                try {
                    start.await();
                    refundMapper.insert(build(no, RefundStatusEnum.PENDING.getCode()));
                    success.incrementAndGet();
                } catch (DuplicateKeyException e) {
                    duplicated.incrementAndGet();
                } catch (Exception ignore) {
                    // 其他异常计入失败，由断言暴露
                } finally {
                    done.countDown();
                }
            }).start();
        }

        start.countDown();
        assertTrue(done.await(10, TimeUnit.SECONDS), "并发插入超时");

        assertEquals(1, success.get(), "只应有一条退款单插入成功");
        assertEquals(1, duplicated.get(), "另一条应被唯一索引拦截");

        Long rows = refundMapper.selectCount(
                Wrappers.<RefundRecord>lambdaQuery().eq(RefundRecord::getOrderId, ORDER_ID));
        assertEquals(1L, rows, "库中只应存在一条退款单");
    }

    @Test
    @DisplayName("退款审核 CAS：第二次审核影响行数为 0")
    void auditCasOnlyOnce() {
        String casNo = uniqueNo("CAS");
        refundMapper.insert(build(casNo, RefundStatusEnum.PENDING.getCode()));
        RefundRecord saved = refundMapper.selectOne(
                Wrappers.<RefundRecord>lambdaQuery().eq(RefundRecord::getRefundNo, casNo));

        LocalDateTime now = LocalDateTime.now();
        int first = refundMapper.casAudit(saved.getId(), RefundStatusEnum.PENDING.getCode(),
                RefundStatusEnum.SUCCESS.getCode(), 1L, now, "通过", now, "MOCK-1");
        int second = refundMapper.casAudit(saved.getId(), RefundStatusEnum.PENDING.getCode(),
                RefundStatusEnum.SUCCESS.getCode(), 1L, now, "通过", now, "MOCK-1");

        assertEquals(1, first, "首次审核应成功");
        assertEquals(0, second, "重复审核应被 CAS 拒绝");
    }

    @Test
    @DisplayName("驳回后释放唯一键，允许重新申请")
    void rejectedRefundReleasesUniqueKey() {
        String re1No = uniqueNo("RE1");
        refundMapper.insert(build(re1No, RefundStatusEnum.PENDING.getCode()));
        RefundRecord saved = refundMapper.selectOne(
                Wrappers.<RefundRecord>lambdaQuery().eq(RefundRecord::getRefundNo, re1No));

        refundMapper.casAudit(saved.getId(), RefundStatusEnum.PENDING.getCode(),
                RefundStatusEnum.REJECTED.getCode(), 1L, LocalDateTime.now(), "理由不充分", null, null);

        // 驳回后 active_order_id 变 NULL，可再次申请
        refundMapper.insert(build(uniqueNo("RE2"), RefundStatusEnum.PENDING.getCode()));
        Long active = refundMapper.selectCount(Wrappers.<RefundRecord>lambdaQuery()
                .eq(RefundRecord::getOrderId, ORDER_ID)
                .eq(RefundRecord::getStatus, RefundStatusEnum.PENDING.getCode()));
        assertEquals(1L, active, "驳回后应能重新发起一条待审退款");
    }
}
