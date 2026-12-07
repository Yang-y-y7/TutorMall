-- ============================================================
-- 家教预约管理系统（TutorMall）数据库脚本 v2
-- MySQL 8.0 / InnoDB / utf8mb4
--
-- 角色模型：
--   家长（user_type=1） —— 学生端，一个家长账号下可维护多个孩子（学员）档案
--   家教老师（user_type=2） —— 老师端，定位为在校大学生，需学籍认证后上架
--   管理员（user_type=3） —— 管理端
--
-- 统一约定：所有表含 id、create_time、update_time、deleted（逻辑删除）
-- ============================================================

DROP DATABASE IF EXISTS `tutor_mall`;
CREATE DATABASE `tutor_mall` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `tutor_mall`;

-- ------------------------------------------------------------
-- 一、用户与权限
-- ------------------------------------------------------------

-- 用户主表（家长、家教老师、管理员共用）
CREATE TABLE `sys_user` (
  `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`        VARCHAR(50)     NOT NULL                COMMENT '登录名',
  `password`        VARCHAR(100)    NOT NULL                COMMENT 'BCrypt 密文',
  `phone`           VARCHAR(20)              DEFAULT NULL   COMMENT '手机号',
  `email`           VARCHAR(100)             DEFAULT NULL   COMMENT '邮箱',
  `nickname`        VARCHAR(50)              DEFAULT NULL   COMMENT '昵称',
  `avatar`          VARCHAR(255)             DEFAULT NULL   COMMENT '头像地址',
  `gender`          TINYINT         NOT NULL DEFAULT 0      COMMENT '0未知 1男 2女',
  `user_type`       TINYINT         NOT NULL DEFAULT 1      COMMENT '1家长（学生端） 2家教老师（老师端） 3管理员（管理端）',
  `real_name`       VARCHAR(50)              DEFAULT NULL   COMMENT '真实姓名',
  `status`          TINYINT         NOT NULL DEFAULT 1      COMMENT '0禁用 1正常 2注销',
  `last_login_time` DATETIME                 DEFAULT NULL   COMMENT '最后登录时间',
  `last_login_ip`   VARCHAR(64)              DEFAULT NULL   COMMENT '最后登录IP',
  `create_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`         TINYINT         NOT NULL DEFAULT 0      COMMENT '逻辑删除 0未删 1已删',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_type_status` (`user_type`, `status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户主表';

-- 后台角色
CREATE TABLE `sys_role` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_name`   VARCHAR(50)     NOT NULL                COMMENT '角色名称',
  `role_code`   VARCHAR(50)     NOT NULL                COMMENT '角色编码',
  `description` VARCHAR(255)             DEFAULT NULL   COMMENT '描述',
  `status`      TINYINT         NOT NULL DEFAULT 1      COMMENT '0停用 1启用',
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     TINYINT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台角色表';

-- 用户-角色关联
CREATE TABLE `sys_user_role` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `role_id`     BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 菜单/按钮权限
CREATE TABLE `sys_permission` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `parent_id`   BIGINT UNSIGNED NOT NULL DEFAULT 0      COMMENT '父级ID，0为顶级',
  `perm_name`   VARCHAR(50)     NOT NULL                COMMENT '权限名称',
  `perm_type`   TINYINT         NOT NULL DEFAULT 1      COMMENT '1目录 2菜单 3按钮',
  `perm_code`   VARCHAR(100)             DEFAULT NULL   COMMENT '权限标识，如 teacher:audit',
  `path`        VARCHAR(200)             DEFAULT NULL   COMMENT '前端路由路径',
  `component`   VARCHAR(200)             DEFAULT NULL   COMMENT '前端组件路径',
  `icon`        VARCHAR(50)              DEFAULT NULL   COMMENT '图标',
  `sort`        INT             NOT NULL DEFAULT 0      COMMENT '排序',
  `status`      TINYINT         NOT NULL DEFAULT 1      COMMENT '0停用 1启用',
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     TINYINT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';

-- 角色-权限关联
CREATE TABLE `sys_role_permission` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `role_id`       BIGINT UNSIGNED NOT NULL,
  `permission_id` BIGINT UNSIGNED NOT NULL,
  `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_perm` (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 学员档案（家长名下的孩子，一个家长可维护多个）
CREATE TABLE `student_profile` (
  `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `parent_id`        BIGINT UNSIGNED NOT NULL COMMENT '家长用户ID',
  `student_name`     VARCHAR(50)     NOT NULL COMMENT '学员姓名',
  `gender`           TINYINT         NOT NULL DEFAULT 0 COMMENT '0未知 1男 2女',
  `birth_year`       SMALLINT                 DEFAULT NULL COMMENT '出生年份',
  `grade_id`         BIGINT UNSIGNED NOT NULL COMMENT '当前年级ID',
  `grade_name`       VARCHAR(30)              DEFAULT NULL COMMENT '年级名称快照',
  `school`           VARCHAR(100)             DEFAULT NULL COMMENT '就读学校',
  `weak_subject_ids` VARCHAR(100)             DEFAULT NULL COMMENT '薄弱科目ID，逗号分隔',
  `learn_goal`       VARCHAR(500)             DEFAULT NULL COMMENT '学习目标与需求描述',
  `is_default`       TINYINT         NOT NULL DEFAULT 0 COMMENT '0否 1默认学员',
  `status`           TINYINT         NOT NULL DEFAULT 1 COMMENT '0停用 1正常',
  `create_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`          TINYINT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_parent_status` (`parent_id`, `status`),
  KEY `idx_grade` (`grade_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学员档案（家长名下的孩子）';

-- ------------------------------------------------------------
-- 二、字典
-- ------------------------------------------------------------

CREATE TABLE `sys_subject` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `subject_name` VARCHAR(30)     NOT NULL COMMENT '科目名称',
  `subject_code` VARCHAR(30)     NOT NULL COMMENT '科目编码',
  `icon`         VARCHAR(255)             DEFAULT NULL COMMENT '图标',
  `sort`         INT             NOT NULL DEFAULT 0,
  `status`       TINYINT         NOT NULL DEFAULT 1 COMMENT '0停用 1启用',
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`      TINYINT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_subject_code` (`subject_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科目字典';

CREATE TABLE `sys_grade` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `grade_name` VARCHAR(30)     NOT NULL COMMENT '年级名称',
  `grade_code` VARCHAR(30)     NOT NULL COMMENT '年级编码',
  `stage`      TINYINT         NOT NULL DEFAULT 1 COMMENT '1小学 2初中 3高中',
  `sort`       INT             NOT NULL DEFAULT 0,
  `status`     TINYINT         NOT NULL DEFAULT 1 COMMENT '0停用 1启用',
  `create_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     TINYINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_grade_code` (`grade_code`),
  KEY `idx_stage_sort` (`stage`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='年级字典';

-- ------------------------------------------------------------
-- 三、家教老师域（在校大学生）
-- ------------------------------------------------------------

CREATE TABLE `teacher_profile` (
  `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`          BIGINT UNSIGNED NOT NULL COMMENT '关联 sys_user.id，一对一',
  `real_name`        VARCHAR(50)              DEFAULT NULL COMMENT '真实姓名',
  `gender`           TINYINT         NOT NULL DEFAULT 0 COMMENT '0未知 1男 2女',
  `school`           VARCHAR(100)             DEFAULT NULL COMMENT '就读高校',
  `major`            VARCHAR(100)             DEFAULT NULL COMMENT '所学专业',
  `enroll_year`      SMALLINT                 DEFAULT NULL COMMENT '入学年份',
  `grade_level`      TINYINT                  DEFAULT NULL COMMENT '当前年级：1大一 2大二 3大三 4大四 5研一 6研二 7研三',
  `education_stage`  TINYINT                  DEFAULT NULL COMMENT '学历阶段：1本科在读 2硕士在读 3博士在读',
  `is_normal_major`  TINYINT         NOT NULL DEFAULT 0 COMMENT '是否师范类专业：0否 1是',
  `gaokao_province`  VARCHAR(30)               DEFAULT NULL COMMENT '高考省份',
  `gaokao_score`     SMALLINT                 DEFAULT NULL COMMENT '高考总分',
  `advantage_desc`   VARCHAR(255)             DEFAULT NULL COMMENT '优势科目与成绩，如「数学 145 分 / 物理竞赛省二」',
  `teach_years`      DECIMAL(3,1)    NOT NULL DEFAULT 0 COMMENT '家教经验年限',
  `city`             VARCHAR(50)              DEFAULT NULL COMMENT '授课城市',
  `district`         VARCHAR(50)              DEFAULT NULL COMMENT '区县',
  `teach_mode`       TINYINT         NOT NULL DEFAULT 1 COMMENT '1线上 2线下 3均可',
  `intro`            TEXT                     DEFAULT NULL COMMENT '自我介绍',
  `teach_style`      VARCHAR(500)             DEFAULT NULL COMMENT '教学风格标签',
  `hourly_price`     DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '展示起价（冗余最低价，便于排序）',
  `rating_avg`       DECIMAL(3,2)    NOT NULL DEFAULT 5.00 COMMENT '平均评分',
  `rating_count`     INT             NOT NULL DEFAULT 0 COMMENT '评价数',
  `order_count`      INT             NOT NULL DEFAULT 0 COMMENT '成交单数',
  `view_count`       INT             NOT NULL DEFAULT 0 COMMENT '浏览量',
  `audit_status`     TINYINT         NOT NULL DEFAULT 0 COMMENT '0待审核 1通过 2驳回',
  `audit_remark`     VARCHAR(255)             DEFAULT NULL COMMENT '审核意见',
  `auditor_id`       BIGINT UNSIGNED          DEFAULT NULL COMMENT '审核人',
  `audit_time`       DATETIME                 DEFAULT NULL COMMENT '审核时间',
  `submit_time`      DATETIME                 DEFAULT NULL COMMENT '最近一次提交审核时间',
  `audit_times`      INT             NOT NULL DEFAULT 0 COMMENT '提交审核次数',
  `status`           TINYINT         NOT NULL DEFAULT 0 COMMENT '0下架 1上架',
  `is_recommend`     TINYINT         NOT NULL DEFAULT 0 COMMENT '0否 1推荐位',
  `credit_score`     INT             NOT NULL DEFAULT 100 COMMENT '信用分',
  `balance`          DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '可提现余额（模拟）',
  `frozen_balance`   DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '冻结金额',
  `create_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`          TINYINT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_audit` (`audit_status`, `submit_time`),
  KEY `idx_search` (`status`, `audit_status`, `city`, `hourly_price`),
  KEY `idx_rating` (`rating_avg`),
  KEY `idx_recommend` (`is_recommend`, `status`),
  KEY `idx_school` (`school`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家教老师档案（在校大学生）';

CREATE TABLE `teacher_certification` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `teacher_id`   BIGINT UNSIGNED NOT NULL COMMENT '关联 teacher_profile.id',
  `cert_type`    TINYINT         NOT NULL DEFAULT 1 COMMENT '1学生证 2学信网在线验证报告 3身份证 4成绩单 5教师资格证 6其他',
  `cert_name`    VARCHAR(100)             DEFAULT NULL COMMENT '材料名称',
  `cert_no`      VARCHAR(100)             DEFAULT NULL COMMENT '学号/证书编号（脱敏存储）',
  `file_url`     VARCHAR(500)    NOT NULL COMMENT '文件地址',
  `audit_status` TINYINT         NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2驳回',
  `audit_remark` VARCHAR(255)             DEFAULT NULL,
  `sort`         INT             NOT NULL DEFAULT 0,
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`      TINYINT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_teacher_id` (`teacher_id`),
  KEY `idx_audit_status` (`audit_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家教老师认证材料';

CREATE TABLE `teacher_subject` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `teacher_id`  BIGINT UNSIGNED NOT NULL COMMENT '老师ID',
  `subject_id`  BIGINT UNSIGNED NOT NULL COMMENT '科目ID',
  `grade_id`    BIGINT UNSIGNED NOT NULL COMMENT '年级ID',
  `price`       DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '该科目年级组合时薪',
  `status`      TINYINT         NOT NULL DEFAULT 1 COMMENT '0停用 1启用',
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     TINYINT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tsg` (`teacher_id`, `subject_id`, `grade_id`),
  KEY `idx_subject_grade` (`subject_id`, `grade_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家教老师可教科目与定价';

-- ------------------------------------------------------------
-- 四、课程与排课
-- ------------------------------------------------------------

CREATE TABLE `course` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `teacher_id`   BIGINT UNSIGNED NOT NULL COMMENT '老师ID',
  `subject_id`   BIGINT UNSIGNED NOT NULL COMMENT '科目ID',
  `grade_id`     BIGINT UNSIGNED NOT NULL COMMENT '年级ID',
  `course_name`  VARCHAR(100)    NOT NULL COMMENT '课程名称',
  `course_type`  TINYINT         NOT NULL DEFAULT 2 COMMENT '1试听课 2正式课1对1 3小班课',
  `duration`     INT             NOT NULL DEFAULT 60 COMMENT '单次时长（分钟）',
  `price`        DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '单次价格',
  `lesson_count` INT             NOT NULL DEFAULT 1 COMMENT '课时包次数',
  `valid_days`   INT             NOT NULL DEFAULT 0 COMMENT '有效期天数，0为不限',
  `description`  TEXT                     DEFAULT NULL COMMENT '课程介绍',
  `sales`        INT             NOT NULL DEFAULT 0 COMMENT '销量',
  `status`       TINYINT         NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`      TINYINT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_teacher_status` (`teacher_id`, `status`),
  KEY `idx_subject_grade` (`subject_id`, `grade_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程/服务定价';

-- 可预约时段（防超卖核心表）
CREATE TABLE `teacher_schedule` (
  `id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `teacher_id`        BIGINT UNSIGNED NOT NULL COMMENT '老师ID（冗余，便于唯一索引）',
  `course_id`         BIGINT UNSIGNED NOT NULL COMMENT '课程ID',
  `teach_date`        DATE            NOT NULL COMMENT '上课日期',
  `start_time`        TIME            NOT NULL COMMENT '开始时间',
  `end_time`          TIME            NOT NULL COMMENT '结束时间',
  `price`             DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '时段快照价',
  `status`            TINYINT         NOT NULL DEFAULT 0 COMMENT '0可约 1已锁定 2已约 3已完成 4已取消释放 5停用',
  `order_id`          BIGINT UNSIGNED          DEFAULT NULL COMMENT '关联订单ID',
  `lock_expire_time`  DATETIME                 DEFAULT NULL COMMENT '锁定过期时间',
  `version`           INT             NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `remark`            VARCHAR(255)             DEFAULT NULL,
  `create_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`           TINYINT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_teacher_slot` (`teacher_id`, `teach_date`, `start_time`),
  KEY `idx_teacher_date_status` (`teacher_id`, `teach_date`, `status`),
  KEY `idx_status_lock_expire` (`status`, `lock_expire_time`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家教老师可预约时段';

-- ------------------------------------------------------------
-- 五、交易域
-- ------------------------------------------------------------

CREATE TABLE `booking_order` (
  `id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_no`          VARCHAR(32)     NOT NULL COMMENT '业务单号',
  `parent_id`         BIGINT UNSIGNED NOT NULL COMMENT '下单家长ID',
  `student_id`        BIGINT UNSIGNED NOT NULL COMMENT '学员ID（student_profile.id）',
  `teacher_id`        BIGINT UNSIGNED NOT NULL COMMENT '老师ID（冗余）',
  `course_id`         BIGINT UNSIGNED NOT NULL COMMENT '课程ID',
  `schedule_id`       BIGINT UNSIGNED NOT NULL COMMENT '时段ID',
  `subject_id`        BIGINT UNSIGNED NOT NULL COMMENT '科目快照',
  `grade_id`          BIGINT UNSIGNED NOT NULL COMMENT '年级快照',
  `student_name`      VARCHAR(50)     NOT NULL COMMENT '学员姓名快照',
  `student_grade`     VARCHAR(30)              DEFAULT NULL COMMENT '学员年级快照',
  `contact_phone`     VARCHAR(20)     NOT NULL COMMENT '家长联系方式',
  `teach_date`        DATE            NOT NULL COMMENT '上课日期（冗余，便于统计）',
  `start_time`        TIME            NOT NULL COMMENT '开始时间',
  `end_time`          TIME            NOT NULL COMMENT '结束时间',
  `lesson_count`      INT             NOT NULL DEFAULT 1 COMMENT '次数',
  `unit_price`        DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '单价快照',
  `total_amount`      DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '应付原价',
  `discount_amount`   DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '优惠金额',
  `pay_amount`        DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '实付金额',
  `platform_fee`      DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '平台抽成',
  `teacher_income`    DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '老师应得',
  `status`            TINYINT         NOT NULL DEFAULT 10 COMMENT '10待支付 20已支付 25老师已确认 30上课中 40待家长确认 50已完成 60已取消 70已关闭 80老师拒单 90退款中 100已退款',
  `pay_type`          TINYINT                  DEFAULT NULL COMMENT '1模拟微信 2模拟支付宝 3余额',
  `pay_time`          DATETIME                 DEFAULT NULL COMMENT '支付时间',
  `expire_time`       DATETIME                 DEFAULT NULL COMMENT '支付截止时间',
  `auto_confirm_time` DATETIME                 DEFAULT NULL COMMENT '自动确认时间',
  `actual_start_time` DATETIME                 DEFAULT NULL COMMENT '实际开始上课',
  `actual_end_time`   DATETIME                 DEFAULT NULL COMMENT '实际结束上课',
  `finish_time`       DATETIME                 DEFAULT NULL COMMENT '完成时间',
  `cancel_time`       DATETIME                 DEFAULT NULL COMMENT '取消时间',
  `cancel_reason`     VARCHAR(255)             DEFAULT NULL COMMENT '取消原因',
  `cancel_by`         TINYINT                  DEFAULT NULL COMMENT '1家长 2老师 3系统 4管理员',
  `refund_status`     TINYINT         NOT NULL DEFAULT 0 COMMENT '0无 1退款中 2已退款 3部分退款',
  `active_schedule_id` BIGINT UNSIGNED         DEFAULT NULL COMMENT '活跃期内=schedule_id，终态置NULL（配合唯一索引）',
  `remark`            VARCHAR(500)             DEFAULT NULL,
  `version`           INT             NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `create_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`           TINYINT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  UNIQUE KEY `uk_active_schedule` (`active_schedule_id`),
  KEY `idx_parent_status` (`parent_id`, `status`, `create_time`),
  KEY `idx_teacher_status` (`teacher_id`, `status`, `teach_date`),
  KEY `idx_expire` (`status`, `expire_time`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_teach_date` (`teach_date`),
  KEY `idx_student` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约订单';

CREATE TABLE `order_status_log` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_id`      BIGINT UNSIGNED NOT NULL,
  `order_no`      VARCHAR(32)     NOT NULL,
  `from_status`   TINYINT         NOT NULL COMMENT '原状态',
  `to_status`     TINYINT         NOT NULL COMMENT '新状态',
  `event`         VARCHAR(50)     NOT NULL COMMENT '事件编码，如 PAY_SUCCESS',
  `operator_id`   BIGINT UNSIGNED          DEFAULT NULL,
  `operator_type` TINYINT         NOT NULL DEFAULT 3 COMMENT '1家长 2老师 3系统 4管理员',
  `remark`        VARCHAR(255)             DEFAULT NULL,
  `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单状态流转日志';

CREATE TABLE `payment_record` (
  `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `pay_no`           VARCHAR(32)     NOT NULL COMMENT '支付单号',
  `order_id`         BIGINT UNSIGNED NOT NULL,
  `order_no`         VARCHAR(32)     NOT NULL,
  `user_id`          BIGINT UNSIGNED NOT NULL,
  `pay_type`         TINYINT         NOT NULL DEFAULT 1 COMMENT '1模拟微信 2模拟支付宝',
  `amount`           DECIMAL(10,2)   NOT NULL DEFAULT 0,
  `channel_trade_no` VARCHAR(64)              DEFAULT NULL COMMENT '模拟第三方流水号',
  `status`           TINYINT         NOT NULL DEFAULT 0 COMMENT '0待支付 1成功 2失败 3已退款 4部分退款',
  `pay_time`         DATETIME                 DEFAULT NULL,
  `callback_time`    DATETIME                 DEFAULT NULL,
  `callback_content` TEXT                     DEFAULT NULL COMMENT '模拟回调报文',
  `idempotent_key`   VARCHAR(64)     NOT NULL COMMENT '幂等键',
  `create_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`          TINYINT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pay_no` (`pay_no`),
  UNIQUE KEY `uk_idempotent_key` (`idempotent_key`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付流水';

CREATE TABLE `refund_record` (
  `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `refund_no`        VARCHAR(32)     NOT NULL COMMENT '退款单号',
  `order_id`         BIGINT UNSIGNED NOT NULL,
  `order_no`         VARCHAR(32)     NOT NULL,
  `payment_id`       BIGINT UNSIGNED          DEFAULT NULL COMMENT '关联支付流水',
  `apply_user_id`    BIGINT UNSIGNED NOT NULL COMMENT '申请人',
  `teacher_id`       BIGINT UNSIGNED          DEFAULT NULL,
  `refund_amount`    DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '实退金额',
  `penalty_amount`   DECIMAL(10,2)   NOT NULL DEFAULT 0 COMMENT '违约金',
  `refund_type`      TINYINT         NOT NULL DEFAULT 1 COMMENT '1家长取消 2老师拒单 3老师取消 4课后争议 5管理员强制',
  `reason`           VARCHAR(500)             DEFAULT NULL,
  `images`           VARCHAR(1000)            DEFAULT NULL COMMENT '举证图片，逗号分隔',
  `status`           TINYINT         NOT NULL DEFAULT 0 COMMENT '0待审核 1通过退款中 2退款成功 3已驳回 4退款失败',
  `audit_user_id`    BIGINT UNSIGNED          DEFAULT NULL,
  `audit_time`       DATETIME                 DEFAULT NULL,
  `audit_remark`     VARCHAR(255)             DEFAULT NULL,
  `refund_time`      DATETIME                 DEFAULT NULL COMMENT '到账时间',
  `channel_refund_no` VARCHAR(64)             DEFAULT NULL COMMENT '模拟退款流水号',
  `create_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`          TINYINT         NOT NULL DEFAULT 0,
  `active_order_id`  BIGINT UNSIGNED GENERATED ALWAYS AS (IF(`deleted` = 0 AND `status` IN (0,1,2), `order_id`, NULL)) STORED
                     COMMENT '活跃期=order_id，终态置NULL（配合唯一索引）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_refund_no` (`refund_no`),
  UNIQUE KEY `uk_active_order` (`active_order_id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_status_create` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款单';

-- ------------------------------------------------------------
-- 六、互动域
-- ------------------------------------------------------------

CREATE TABLE `review` (
  `id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_id`          BIGINT UNSIGNED NOT NULL COMMENT '订单ID，一单一评',
  `parent_id`         BIGINT UNSIGNED NOT NULL COMMENT '评价家长',
  `student_id`        BIGINT UNSIGNED NOT NULL COMMENT '学员ID',
  `teacher_id`        BIGINT UNSIGNED NOT NULL,
  `course_id`         BIGINT UNSIGNED          DEFAULT NULL,
  `rating`            TINYINT         NOT NULL DEFAULT 5 COMMENT '总评分1-5',
  `attitude_score`    TINYINT         NOT NULL DEFAULT 5 COMMENT '态度分',
  `quality_score`     TINYINT         NOT NULL DEFAULT 5 COMMENT '质量分',
  `punctuality_score` TINYINT         NOT NULL DEFAULT 5 COMMENT '守时分',
  `content`           VARCHAR(500)             DEFAULT NULL COMMENT '评价内容',
  `images`            VARCHAR(1000)            DEFAULT NULL COMMENT '图片，逗号分隔，最多3张',
  `is_anonymous`      TINYINT         NOT NULL DEFAULT 0 COMMENT '0否 1匿名',
  `reply_content`     VARCHAR(500)             DEFAULT NULL COMMENT '老师回复',
  `reply_time`        DATETIME                 DEFAULT NULL,
  `status`            TINYINT         NOT NULL DEFAULT 1 COMMENT '0待审 1显示 2隐藏',
  `top_flag`          TINYINT         NOT NULL DEFAULT 0 COMMENT '0普通 1精选',
  `create_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`           TINYINT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`),
  KEY `idx_teacher_rating` (`teacher_id`, `status`, `rating`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价';

CREATE TABLE `favorite` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `parent_id`   BIGINT UNSIGNED NOT NULL COMMENT '收藏人（家长）',
  `teacher_id`  BIGINT UNSIGNED NOT NULL,
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_parent_teacher` (`parent_id`, `teacher_id`),
  KEY `idx_teacher_id` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏老师';

CREATE TABLE `message` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`      BIGINT UNSIGNED NOT NULL COMMENT '接收人',
  `type`         TINYINT         NOT NULL DEFAULT 1 COMMENT '1系统 2订单 3审核 4退款 5评价 6公告 7聊天',
  `title`        VARCHAR(100)    NOT NULL,
  `content`      VARCHAR(1000)            DEFAULT NULL,
  `biz_id`       BIGINT UNSIGNED          DEFAULT NULL COMMENT '业务ID',
  `biz_type`     VARCHAR(30)              DEFAULT NULL COMMENT '业务类型，如 order',
  `is_read`      TINYINT         NOT NULL DEFAULT 0 COMMENT '0未读 1已读',
  `read_time`    DATETIME                 DEFAULT NULL,
  `send_channel` TINYINT         NOT NULL DEFAULT 1 COMMENT '1站内 2短信 3邮件',
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`      TINYINT         NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_user_read` (`user_id`, `is_read`, `create_time`),
  KEY `idx_type_create` (`type`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内消息';

-- ------------------------------------------------------------
-- 七、系统与扩展
-- ------------------------------------------------------------

CREATE TABLE `operation_log` (
  `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`         BIGINT UNSIGNED          DEFAULT NULL,
  `user_name`       VARCHAR(50)              DEFAULT NULL,
  `module`          VARCHAR(50)     NOT NULL COMMENT '模块',
  `operation`       VARCHAR(100)    NOT NULL COMMENT '操作描述',
  `method`          VARCHAR(200)             DEFAULT NULL COMMENT '方法全名',
  `request_uri`     VARCHAR(255)             DEFAULT NULL,
  `request_method`  VARCHAR(10)              DEFAULT NULL,
  `request_param`   TEXT                     DEFAULT NULL,
  `response_result` TEXT                     DEFAULT NULL,
  `ip`              VARCHAR(64)              DEFAULT NULL,
  `cost_time`       BIGINT          NOT NULL DEFAULT 0 COMMENT '耗时毫秒',
  `status`          TINYINT         NOT NULL DEFAULT 1 COMMENT '0失败 1成功',
  `error_msg`       TEXT                     DEFAULT NULL,
  `create_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_time` (`user_id`, `create_time`),
  KEY `idx_module` (`module`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台操作日志';

