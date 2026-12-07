-- ============================================================
-- 2026-10-27  退款单并发护栏
-- 背景：refund_record.order_id 原本只有普通索引，退款申请是「先 count 再 insert」，
--       并发双请求可生成两张待审退款单；审核是「先 select 再 updateById」，
--       双管理员并发审核会重复写支付流水与站内信。
-- 方案：与 booking_order.active_schedule_id 同一思路——用生成列 + 唯一索引，
--       只约束「活跃期」（0 待审 / 1 退款中 / 2 退款成功）内一个订单只能有一条退款单；
--       驳回（3）、失败（4）后生成列为 NULL，不占唯一键，允许重新申请。
-- 执行前请先备份：mysqldump -uroot -p --databases tutor_mall > backup_before_refund_uk.sql
-- ============================================================

-- 1. 历史数据去重：同一订单多条活跃退款单时，只保留 id 最大（最新）的一条，其余置为已驳回
UPDATE refund_record r
  JOIN (
        SELECT order_id, MAX(id) AS keep_id
          FROM refund_record
         WHERE status IN (0, 1, 2) AND deleted = 0
         GROUP BY order_id
        HAVING COUNT(*) > 1
       ) t ON r.order_id = t.order_id
   SET r.status = 3,
       r.audit_remark = '重复退款单，系统自动关闭'
 WHERE r.id <> t.keep_id
   AND r.status IN (0, 1, 2)
   AND r.deleted = 0;

-- 2. 生成列 + 唯一索引
ALTER TABLE refund_record
  ADD COLUMN `active_order_id` BIGINT UNSIGNED
    GENERATED ALWAYS AS (IF(`deleted` = 0 AND `status` IN (0, 1, 2), `order_id`, NULL)) STORED
    COMMENT '活跃期=order_id，终态置NULL（配合唯一索引）',
  ADD UNIQUE KEY `uk_active_order` (`active_order_id`);
