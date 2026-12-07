-- ============================================================
-- 2026-10-20 数据治理脚本
-- 1) 清理权限表里的残留项（优惠券模块已移除、老师管理无对应页面）
-- 2) 补齐按钮级权限码（user:edit / order:close / refund:audit）
-- 3) 删除 5 张无代码引用的表
-- 4) 清空测试数据，重置老师统计与时段状态
-- 执行前已备份：sql/backup/tutor_mall_20261020_before_cleanup.sql
-- ============================================================

-- ---------- 1. 权限清理 ----------
DELETE FROM sys_role_permission WHERE permission_id IN (
    SELECT id FROM sys_permission WHERE perm_code IN ('coupon:list', 'teacher:list')
);
DELETE FROM sys_permission WHERE perm_code IN ('coupon:list', 'teacher:list');

-- ---------- 2. 补齐按钮权限 ----------
INSERT INTO sys_permission (parent_id, perm_name, perm_type, perm_code, sort, status)
SELECT 2, '启用或禁用账号', 3, 'user:edit', 201, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE perm_code = 'user:edit');

INSERT INTO sys_permission (parent_id, perm_name, perm_type, perm_code, sort, status)
SELECT 5, '强制关闭订单', 3, 'order:close', 202, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE perm_code = 'order:close');

INSERT INTO sys_permission (parent_id, perm_name, perm_type, perm_code, sort, status)
SELECT 6, '审核退款', 3, 'refund:audit', 203, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE perm_code = 'refund:audit');

-- 超级管理员拥有全部权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, p.id FROM sys_permission p
WHERE p.perm_code IN ('user:edit', 'order:close', 'refund:audit')
  AND NOT EXISTS (
      SELECT 1 FROM sys_role_permission rp WHERE rp.role_id = 1 AND rp.permission_id = p.id
  );

-- ---------- 3. 删除无引用表 ----------
DROP TABLE IF EXISTS `coupon`;
DROP TABLE IF EXISTS `user_coupon`;
DROP TABLE IF EXISTS `file_record`;
DROP TABLE IF EXISTS `teacher_stat_daily`;
DROP TABLE IF EXISTS `withdraw_record`;

-- ---------- 4. 清空业务测试数据 ----------
TRUNCATE TABLE `booking_order`;
TRUNCATE TABLE `order_status_log`;
TRUNCATE TABLE `payment_record`;
TRUNCATE TABLE `refund_record`;
TRUNCATE TABLE `review`;
TRUNCATE TABLE `message`;
TRUNCATE TABLE `operation_log`;
TRUNCATE TABLE `favorite`;

-- ---------- 5. 重置老师统计与时段 ----------
UPDATE teacher_profile
   SET order_count = 0,
       balance = 0,
       rating_count = 0,
       rating_avg = 5.00,
       view_count = 0;

UPDATE teacher_schedule
   SET status = 0,
       order_id = NULL,
       lock_expire_time = NULL;
