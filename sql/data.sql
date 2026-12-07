-- ============================================================
-- 家教预约管理系统 基础数据
-- 说明：仅包含纯字典类数据；账号由应用启动时 DataInitializer 用 BCrypt 生成
-- ============================================================
USE `tutor_mall`;

-- 科目字典
INSERT INTO `sys_subject` (`subject_name`, `subject_code`, `sort`, `status`) VALUES
('语文', 'chinese',   1, 1),
('数学', 'math',      2, 1),
('英语', 'english',   3, 1),
('物理', 'physics',   4, 1),
('化学', 'chemistry', 5, 1),
('生物', 'biology',   6, 1),
('政治', 'politics',  7, 1),
('历史', 'history',   8, 1),
('地理', 'geography', 9, 1);

-- 年级字典
INSERT INTO `sys_grade` (`grade_name`, `grade_code`, `stage`, `sort`, `status`) VALUES
('一年级', 'g1',  1, 1, 1),
('二年级', 'g2',  1, 2, 1),
('三年级', 'g3',  1, 3, 1),
('四年级', 'g4',  1, 4, 1),
('五年级', 'g5',  1, 5, 1),
('六年级', 'g6',  1, 6, 1),
('初一',   'g7',  2, 7, 1),
('初二',   'g8',  2, 8, 1),
('初三',   'g9',  2, 9, 1),
('高一',   'g10', 3, 10, 1),
('高二',   'g11', 3, 11, 1),
('高三',   'g12', 3, 12, 1);

-- 后台角色
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`, `status`) VALUES
('超级管理员', 'SUPER_ADMIN', '拥有全部权限', 1),
('审核员',     'AUDITOR',     '负责老师资质审核', 1),
('客服',       'SERVICE',     '负责订单与退款处理', 1);

-- 菜单权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `perm_name`, `perm_type`, `perm_code`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(1,  0,  '数据看板', 2, 'dashboard:view',     '/admin/dashboard',  'admin/dashboard/index',  'DataLine',   10, 1),
(2,  0,  '用户管理', 2, 'user:list',          '/admin/user',       'admin/user/index',       'User',       20, 1),
(3,  0,  '老师审核', 2, 'teacher:audit:list', '/admin/teacher-audit','admin/teacher-audit/index','Stamp',   30, 1),
(4,  0,  '老师管理', 2, 'teacher:list',       '/admin/teacher',    'admin/teacher/index',    'Avatar',     40, 1),
(5,  0,  '订单管理', 2, 'order:list',         '/admin/order',      'admin/order/index',      'Tickets',    50, 1),
(6,  0,  '退款审核', 2, 'refund:list',        '/admin/refund',     'admin/refund/index',     'RefreshLeft',60, 1),
(7,  0,  '评价管理', 2, 'review:list',        '/admin/review',     'admin/review/index',     'ChatDotRound',70,1),
(8,  0,  '字典管理', 2, 'dict:list',          '/admin/dict',       'admin/dict/index',       'Collection', 80, 1),
(10, 0,  '操作日志', 2, 'log:list',           '/admin/log',        'admin/log/index',        'Document',  100, 1),
(11, 7,  '隐藏评价', 3, 'review:hide',        NULL,                NULL,                      NULL,        101, 1),
(12, 8,  '新增字典', 3, 'dict:add',           NULL,                NULL,                      NULL,        102, 1),
(13, 8,  '编辑字典', 3, 'dict:edit',          NULL,                NULL,                      NULL,        103, 1),
(14, 8,  '删除字典', 3, 'dict:delete',        NULL,                NULL,                      NULL,        104, 1),
(15, 5,  '导出订单', 3, 'order:export',       NULL,                NULL,                      NULL,        105, 1),
(16, 3,  '审核老师', 3, 'teacher:audit',      NULL,                NULL,                      NULL,        106, 1),
(17, 4,  '老师上下架', 3, 'teacher:toggle',   NULL,                NULL,                      NULL,        107, 1);

-- 超级管理员拥有全部菜单权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission`;
