# 家教预约管理系统（TutorMall）

面向 **大学生家教** 的 C2C 撮合平台：家长为孩子挑老师、按时段预约、课后评价；在校大学生认证入驻、设置科目时薪、接单授课；平台审核资质并抽成。

- **定位**：本科毕业设计 / 课程设计
- **架构**：单体应用 + 前后端分离（不拆微服务的理由见 [`docs/architecture.md`](docs/architecture.md)）
- **当前进度**：P0 地基、三端角色重构、P1 交易闭环、P2 体验增强、P3 亮点打磨均已完成

---

## 一、三个角色 · 三端

| 角色 | `user_type` | 端 | 是谁 | 能做什么 |
|---|---|---|---|---|
| 家长 | 1 | 学生端 `/parent` | 给孩子找家教的家长 | 维护孩子档案、浏览老师、下单支付、确认完成、评价 |
| 家教老师 | 2 | 老师端 `/teacher` | **在校大学生** | 提交学籍认证、设置可教科目与时薪、接单授课、查看收入 |
| 管理员 | 3 | 管理端 `/admin` | 平台运营 | 老师资质审核、上下架、字典维护、订单与退款干预、看板、导出 |

> **建模要点**：一个「家长账号」下可以维护多个「学员档案」（`student_profile`），下单时指定具体孩子；
> 「家教老师」的档案按在校大学生建模（学校 / 专业 / 入学年份 / 当前年级 / 高考成绩 / 优势科目），
> 认证材料是学生证、学信网报告而非教师资格证——这是本系统与通用家教平台最大的差别。

---

## 二、技术栈

| 层次 | 选型 |
|---|---|
| 后端 | Spring Boot 3.2.5 · JDK 17 · Spring Security 6 + JWT · MyBatis-Plus 3.5.5 |
| 存储 | MySQL 8.0 · Redis 7（Lettuce） |
| 中间件能力 | Redis 缓存 / 分布式锁 / 延迟队列 / 限流 / 登录态 |
| 文档 | Knife4j 4.5（OpenAPI 3） |
| 前端 | Vue 3.4 · Vite 5 · Vue Router 4 · Pinia 2 · Element Plus 2.7 · ECharts 5 |
| 构建 | Maven 3.9 · npm |

---

## 三、快速启动

### 1. 准备环境

- JDK 17（**Maven 必须用 JDK 17 运行，JDK 8 会直接编译失败**）
- Maven 3.6+、Node.js 18+
- MySQL 8.0（默认 `localhost:3306`，账号 `root / 123456`）
- Redis 6+（默认 `localhost:6379`，无密码）

### 2. 初始化数据库

```bash
mysql -uroot -p123456 < sql/schema.sql
mysql -uroot -p123456 < sql/data.sql
```

脚本会重建 `tutor_mall` 库，建 21 张表并写入科目、年级、角色与菜单权限。

### 3. 启动后端

双击 `start-backend.bat`（脚本内已固定 JDK 17），或手动执行：

```bash
export JAVA_HOME="C:/Program Files/Microsoft/jdk-17.0.7.7-hotspot"
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8080
```

接口文档：<http://localhost:8080/doc.html>

### 4. 启动前端

双击 `start-frontend.bat`，或：

```bash
cd frontend
npm install
npm run dev
```

访问 <http://127.0.0.1:5173>，`/api` 与 `/uploads` 均已代理到后端 8080。

### 5. 演示账号

| 角色 | 账号 | 密码 | 说明 |
|---|---|---|---|
| 管理员 | `admin` | `admin123` | 可直接审核老师；用户管理里可见每位老师的入驻/上架状态 |
| 家长 | `parent01` | `123456` | 名下两个孩子：王小明（五年级）、王小雨（初二） |
| 家教老师 | `teacher01` | `123456` | 华东师范大学 数学师范 大二，带 2 份认证材料，**已通过并上架** |
| 家教老师 | `teacher02` | `123456` | 上海交通大学 物理学 大三，**已通过并上架** |

账号由 `DataInitializer` 在首次启动时幂等创建，密码 BCrypt 存储。
演示认证材料是占位图（`uploads/demo/*.svg`），仅用于跑通上传与审核流程。

---

## 四、数据模型（21 张表）

| 分组 | 表 | 说明 |
|---|---|---|
| 用户权限 | `sys_user` `sys_role` `sys_user_role` `sys_permission` `sys_role_permission` | 三端用户 + 管理端 RBAC |
| 学员 | `student_profile` | **家长名下的孩子**，一个家长最多 5 个 |
| 老师 | `teacher_profile` `teacher_certification` `teacher_subject` | 大学生档案 / 认证材料 / 科目定价 |
| 字典 | `sys_subject` `sys_grade` | 科目、年级 |
| 课程排课 | `course` `teacher_schedule` | 课程定价、可约时段 |
| 交易 | `booking_order` `order_status_log` `payment_record` `refund_record` | 订单、状态流水、支付、退款 |
| 互动 | `review` `favorite` `message` | 评价、收藏、站内信 |
| 系统 | `operation_log` | 管理端写操作留痕 |

两个值得单独说明的设计：

1. **`teacher_subject` 用物理删除**。表上有唯一索引 `(teacher_id, subject_id, grade_id)`，
   而 MyBatis-Plus 的逻辑删除只把 `deleted` 置 1，行仍在表里，同一组合再次插入会直接撞唯一索引。
   定价属于「配置型从表」，全量覆盖 + 物理删除是正确语义。
2. **`booking_order.active_schedule_id`**（P1 使用）。普通 `UNIQUE(schedule_id)` 会让「取消后重订同一时段」失败；
   改成「活跃订单写值、终态置 NULL」的冗余列，既保数据库级唯一约束，又允许时段复用。

---

## 五、目录结构

```
TutorMall/
├── sql/
│   ├── schema.sql                 21 张表全量建表脚本
│   └── data.sql                   科目、年级、角色、菜单权限
├── docs/architecture.md           架构决策说明（为什么这么设计）
├── uploads/demo/                  演示用认证材料占位图
├── src/main/java/com/example/tutormall/
│   ├── common/
│   │   ├── entity/BaseEntity      公共字段基类（id/时间/逻辑删除）
│   │   ├── enums/                 用户类型、审核状态、年级、学历、授课方式、材料类型
│   │   ├── result/                统一返回体 R、错误码、分页封装
│   │   ├── exception/             业务异常 + 全局异常处理
│   │   ├── security/              JWT 过滤器、登录用户、Security 配置
│   │   ├── storage/               文件存储抽象 + 本地实现 + 上传接口
│   │   ├── config/                MyBatis-Plus、Redis、Knife4j、Jackson、静态资源
│   │   ├── constant/              Redis key 统一收口
│   │   ├── init/                  演示数据初始化
│   │   └── utils/                 安全上下文、请求工具
│   └── module/
│       ├── auth/                  注册、密码/验证码登录、退出
│       ├── user/                  用户实体与权限查询
│       ├── student/               学员档案（家长端）
│       ├── teacher/               入驻资料、认证材料、科目定价、审核（老师端 + 管理端）
│       ├── dict/                  科目 / 年级字典
│       ├── course/                课程上下架（老师端）
│       ├── schedule/              可约时段与排课（老师端）
│       ├── order/                 下单支付、状态机、退款、定时关单
│       ├── review/                评价与回复、评分重算
│       ├── favorite/              收藏老师（家长端）
│       ├── message/               站内消息 + WebSocket 推送
│       ├── stat/                  管理端看板指标
│       └── system/                操作日志、数据导出
├── frontend/src/
│   ├── api/                       按模块封装接口
│   ├── router/                    常量路由 + 按角色动态路由
│   ├── stores/                    Pinia 用户状态 + 未读数
│   ├── layout/                    家长端 / 老师端 / 管理端三套布局
│   └── views/                     parent / teacher / admin / login
├── start-backend.bat
└── start-frontend.bat
```

---

## 六、已实现功能

### 家长端
- 登录 / 注册（短信登录仅限已绑定手机号的账号；注册页签：**账号注册**——选身份 + 账号 + 密码即可，不需要手机号与验证码；手机号在「个人资料」里自行绑定，绑定后可用手机号登录）
- 孩子档案：新增、编辑、删除、设为默认（最多 5 个，首个自动默认；删除默认后自动顺延）
- **找老师**：关键字、科目、年级、城市、授课方式、价格区间筛选，按综合 / 评分 / 成交 / 价格排序
- **老师主页**：档案、认证材料、上架课程、近 14 天可约时段、学员评价、收藏
- **下单支付**：选时段 → 选孩子 → 15 分钟内模拟支付（幂等令牌 + CAS 抢时段）
- **订单管理**：按状态筛选、详情时间轴、取消、申请退款、确认完成、提交评价
- **收藏与消息**：收藏老师、站内消息与未读数（WebSocket 实时推送）
- **我的评价**：已发表评价列表，含老师回复

### 老师端
- 入驻资料：学校、专业、入学年份、当前年级、学历阶段、是否师范、高考省份与总分、优势说明、
  授课城市/方式、时薪、自我介绍
- 可教科目与定价：科目 × 年级 × 时薪，全量覆盖保存，自动回写最低价
- 认证材料：上传学生证 / 学信网报告 / 身份证 / 成绩单 / 教师资格证 / 其他，支持预览与删除
- 提交审核：校验「至少 1 份材料 + 至少 1 条科目定价」，避免空资料进入审核队列
- **课程管理**：增删改查、上下架、类型（试听 / 1 对 1 / 小班）、时长与价格
- **排课**：按「日期范围 + 每周哪几天 + 每天哪些时段」批量生成，自动跳过区间重叠
- **接单与履约**：确认接单 / 拒单、开始上课、结束上课
- **评价与收入**：查看收到的评价并回复；收入明细（累计收入、已完成课时、每单平台抽成后所得）

### 管理端
- 数据看板：家长数、学员数、在架老师、待审核、订单数、GMV、平台抽成；
  **4 张 ECharts 图表**（近 7/30/90 天订单与成交趋势、科目分布、订单状态分布、老师成交排行）
- 老师审核：按状态筛选、关键字搜索、详情抽屉（材料大图预览、基本信息、科目定价）、
  通过并上架 / 驳回（必填原因，回写材料与档案）
- 老师上下架
- **用户管理**：按角色/状态筛选，禁用后立即踢下线（登录态失效），可恢复
- **评价管理**：查看全部评价、隐藏违规评价并自动重算老师评分、可恢复
- **订单管理**：全量查询、详情时间轴、强制关闭待支付订单
- **退款审核**：待审列表、同意（模拟原路退回并释放时段）/ 驳回（订单回到退款前状态）
- 字典管理：科目、年级的增删改查（写操作后自动失效 Redis 缓存）
- **Excel 导出**：订单、退款单按当前筛选条件导出（EasyExcel，单次上限 1 万条）
- **操作日志**：审核、上下架、字典变更、退款、评价隐藏等 19 个写操作自动留痕，可按模块/操作人/结果筛选

### 交易核心机制
- **防超卖三层**：区间重叠校验 + `uk_teacher_slot` 唯一索引 + `WHERE status = 0` 单条 CAS
- **订单状态机**：11 状态、12 个事件，允许流转表 + CAS 更新 + 状态日志时间轴
- **幂等**：下单令牌（Redis SETNX）、支付回调（支付单状态前置校验）、评价（`uk_order_id`）
- **退款规则**：距开课 ≥ 24 小时全额退；不足 24 小时扣 20% 违约金；老师拒单一律全额退
- **超时兜底**：Redis ZSet 延迟队列（秒级）+ 扫表任务（分钟级）+ 锁定释放，三重保障
- **结算**：完成时按平台抽成 10% 拆分，老师余额与成交数用 SQL 自增，避免并发覆盖

### 平台能力
- 统一返回体、六段式错误码、全局异常（参数校验 / 唯一索引冲突 / 权限不足 / 兜底 500）
- JWT（jti + Redis 登录态 + 黑名单，可登出失效）
- 三端 RBAC：`ROLE_PARENT` / `ROLE_TEACHER` / `ROLE_ADMIN` + 管理端按钮级权限码
- 文件上传：本地存储（10MB、类型白名单），接口抽象为 `FileStorageService`，可平滑替换 MinIO
- Redis：字典缓存、登录态、验证码频控、下单幂等令牌、超时关单延迟队列
- **WebSocket 实时推送**：登录后建立连接，订单与退款消息实时弹出并更新未读角标，断线 5 秒自动重连
- **AOP 操作日志**：注解式埋点，参数自动脱敏（密码/验证码），失败也记录，日志写入异常不影响业务
- **接口限流**：`@RateLimit` + Redis Lua 固定窗口，登录 10 次/分钟/IP、下单 20 次/分钟
- **热门老师排行**：Redis ZSet 按周分桶，浏览一次加权 1 分，榜单为空时按评分兜底
- **老师主页两级缓存**：Caffeine（30 秒，单机）+ Redis（5 分钟 + 随机抖动），
  资料/课程/排课/评价变更时主动失效；`/api/admin/cache/stats` 可看命中率

---

## 七、项目亮点

| 亮点 | 实现 | 为什么值得说 |
|---|---|---|
| **防超卖三层护栏** | 排课时段区间重叠校验 → `uk_teacher_slot` 唯一索引 → `WHERE status = 0` 单行 CAS；下单先插订单（`active_schedule_id` 只对活跃订单唯一）再抢时段，抢失败整体回滚 | 不靠分布式锁，用数据库约束兜住并发；取消/超时后同一时段可以重新被约 |
| **可穷举单测的状态机** | `OrderTransitions` 把 11 状态 × 12 事件的允许流转表抽成不依赖 Spring 的纯函数；`OrderStateMachine` 只负责 CAS 更新 + 写 `order_status_log` | 状态流转能被单元测试覆盖，前端订单详情的时间轴直接读日志表 |
| **老师主页两级缓存** | Caffeine 30 秒（L1）→ Redis 300~360 秒随机抖动（L2）→ DB；任一缓存异常降级回源，资料/课程/排课/评价变更主动失效；收藏状态不进缓存，回填前浅拷贝 | 缓解详情接口五类数据聚合的读压力，`/api/admin/cache/stats` 可直接看命中率 |
| **超时三重兜底** | Redis ZSet 延迟队列（秒级）+ 扫表任务（分钟级）+ 超期锁定释放；7 天未确认自动完成 | 任一环失效都不会让时段被永久占用；逐单 `REQUIRES_NEW`，一单失败不阻塞其余 |
| **幂等与一致性** | 下单令牌 Redis SETNX、支付回调前置状态校验、评价 `uk_order_id`、退款生成列 `active_order_id` 唯一约束；延迟任务与站内信在事务提交后才投递 | 重复点击、重复回调、重复申请退款都只生效一次，不留孤儿任务 |
| **工程化配套** | `@RateLimit` + Lua 固定窗口原子计数（Redis 异常放行）、AOP 操作日志（密码/验证码脱敏）、WebSocket 消息先落库再推送、EasyExcel 导出、JWT jti 黑名单即时失效 | 限流/审计/通知/导出/登录态都是可复用的切面或抽象，不是散落在业务里的特例 |

> 以上均为已实现并通过脚本验证的能力，具体设计取舍见 [`docs/architecture.md`](docs/architecture.md)，验证方式见文末「端到端验证」。

---

## 八、核心链路

从「老师上架可约时段」到「家长完成支付与评价」的主链路，以及退款、超时两条异常分支：

```mermaid
flowchart TD
    A[老师提交入驻资料与认证材料] --> B[管理员审核通过并上架]
    B --> C[老师按周批量排课生成可约时段]
    C --> D[家长多条件筛选进入老师主页]
    D --> E[选时段与孩子 获取下单幂等令牌]
    E --> F[创建订单 唯一索引兜底]
    F --> G[CAS 抢占时段 15分钟内模拟支付]
    G --> H[支付回调幂等校验]
    H --> I[老师接单或拒单]
    I -->|接单| J[开始上课 结束上课]
    J --> K[家长确认 或 7天自动确认]
    K --> L[结算抽成10% 家长评价并重算均分]
    I -->|拒单| M[退款中 24小时全额 不足扣20%]
    F -->|超时未支付| N[延迟队列与扫表关单 释放时段]
    M --> O[管理员退款审核]
    O --> P[退款成功 时段重新可约]
```

分阶段说明：

1. **供给就绪**：老师填写入驻资料、上传学生证/学信网报告等认证材料、设置科目时薪，提交后由管理员审核上架；排课按「日期范围 + 每周几 + 每天哪些时段」批量生成，区间重叠自动跳过。
2. **检索与详情**：家长按科目、年级、城市、授课方式、价格筛选并排序；老师主页走 L1→L2→DB 两级缓存，每次浏览还会给 Redis 周榜加 1 分。
3. **下单交易**：先取幂等令牌，再插订单并 CAS 抢时段；15 分钟内完成模拟支付，回调做状态前置校验防重复；超时未支付由延迟队列 + 扫表关单并释放时段。
4. **履约结算**：老师接单 → 开始上课 → 结束上课，家长确认或 7 天自动确认后进入已完成；平台抽成 10%，老师余额与成交数用 SQL 自增；一单一评并重算老师均分。
5. **异常分支**：家长取消或老师拒单进入退款中，按「距开课是否满 24 小时」计算全额或扣 20% 违约金，管理员审核通过后退款并释放时段；消息先落库再经 WebSocket 推送，离线不丢。

---

## 九、主要接口

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/auth/login` | 账号密码登录 |
| POST | `/api/auth/sms-code` | 发送验证码（开发环境回显） |
| POST | `/api/auth/login/sms` | 验证码登录 |
| GET | `/api/parent/students` | 我的孩子列表 |
| POST | `/api/parent/students` | 新增孩子 |
| PUT | `/api/parent/students/{id}/default` | 设为默认孩子 |
| GET | `/api/teacher/profile` | 我的入驻资料 |
| PUT | `/api/teacher/profile` | 保存入驻资料 |
| POST | `/api/teacher/profile/submit` | 提交审核 |
| PUT | `/api/teacher/subjects` | 保存可教科目与定价 |
| POST | `/api/teacher/certifications` | 新增认证材料 |
| GET | `/api/admin/teacher/audits` | 审核列表 |
| GET | `/api/admin/teacher/{id}` | 入驻详情 |
| POST | `/api/admin/teacher/{id}/audit` | 通过 / 驳回 |
| POST | `/api/admin/teacher/{id}/status` | 上架 / 下架 |
| POST | `/api/file/upload` | 上传文件 |
| GET | `/api/user/profile` | 我的个人资料（手机号本人可见明文） |
| PUT | `/api/user/profile` | 更新昵称 / 绑定或解绑手机号 |
| GET | `/api/admin/dashboard/overview` | 看板指标 |
| GET | `/api/teachers` | 老师列表（公开，多条件筛选） |
| GET | `/api/teachers/{id}` | 老师主页（公开） |
| GET | `/api/teachers/{id}/schedules` | 老师可约时段（公开） |
| GET | `/api/parent/orders/token` | 获取下单幂等令牌 |
| POST | `/api/parent/orders` | 创建订单（CAS 抢时段） |
| POST | `/api/parent/orders/{id}/pay` | 发起模拟支付 |
| POST | `/api/parent/orders/pay/callback` | 模拟支付回调（幂等） |
| POST | `/api/parent/orders/{id}/cancel` | 取消 / 申请退款 |
| POST | `/api/parent/orders/{id}/confirm` | 确认完成 |
| GET | `/api/teacher/courses` | 我的课程 |
| POST | `/api/teacher/schedules/batch` | 按周批量排课 |
| GET | `/api/teacher/schedules` | 按月查看排课 |
| POST | `/api/teacher/orders/{id}/confirm` | 老师确认接单 |
| POST | `/api/teacher/orders/{id}/start` | 开始上课 |
| POST | `/api/teacher/orders/{id}/end` | 结束上课 |
| POST | `/api/reviews` | 提交评价（一单一评） |
| GET | `/api/admin/orders` | 全量订单 |
| GET | `/api/admin/refunds` | 退款单列表 |
| POST | `/api/admin/refunds/{id}/audit` | 退款审核 |
| GET | `/api/admin/dashboard/charts` | 看板图表数据 |
| GET | `/api/admin/orders/export` | 导出订单 Excel |
| GET | `/api/admin/refunds/export` | 导出退款单 Excel |
| GET | `/api/admin/logs` | 操作日志 |
| WS | `/ws/message?token=xxx` | 站内信实时推送 |
| GET | `/api/teachers/hot` | 本周热门老师 |
| GET | `/api/admin/users` | 用户列表 |
| POST | `/api/admin/users/{id}/status` | 禁用 / 启用账号 |
| GET | `/api/admin/reviews` | 评价管理列表 |
| POST | `/api/admin/reviews/{id}/status` | 隐藏 / 恢复评价 |
| GET | `/api/admin/cache/stats` | 老师主页缓存命中统计 |

完整文档见 Knife4j：<http://localhost:8080/doc.html>

### 端到端验证

```bash
bash scripts/e2e-trade.sh
```

```bash
bash scripts/e2e-trade.sh     # 交易闭环 31 项
bash scripts/e2e-admin.sh     # 管理模块与缓存 8 项
node scripts/ws-check.mjs <token>  # WebSocket 推送自检

# 前端交互验证（需 Edge headless + 前端 dev server）
node scripts/e2e-full.mjs          # 全量接口回归 95 项（三端主链路，自动清理临时数据）
node frontend/scripts/check-drag.mjs free   # 排课周历拖选（真实鼠标事件）
node frontend/scripts/check-routes.mjs      # 三端 23 个页面冒烟（内容 + JS 异常）
```

两组脚本合计 **39 项断言**，覆盖下单支付、退款、评价、并发防超卖、
封禁踢下线、评价隐藏重算评分、多级缓存命中。

`e2e-full.mjs` 为新增的全量回归：95 个用例覆盖三端 90 个接口（含订单全生命周期、
退款审核、评价隐藏恢复、字典 CRUD、导出、缓存统计、老师入驻闭环），跑完自动清理测试数据。

`e2e-trade.sh`：搜索老师 → 看主页 → 下单 → 支付 → 老师接单/上课/结课 → 家长确认 → 评价
→ 退款申请与审核 → 5 个并发请求抢同一时段。
`e2e-admin.sh`：缓存命中统计 → 禁用账号并验证旧 token 失效 → 评价隐藏/恢复与评分重算。

---

## 十、后续计划

| 阶段 | 内容 |
|---|---|
| 可选 | JMeter 压测报告、Docker Compose 一键部署 |
| 说明 | 当前固定窗口限流在分钟边界存在临界突刺，生产可换滑动窗口或令牌桶 |

---

## 十一、常见问题

**1. `mvn` 报 `invalid target release: 17`**
Maven 正在使用 JDK 8。执行 `mvn -v` 确认 `Java version` 是 17，否则设置 `JAVA_HOME` 指向 JDK 17。

**2. 启动报端口 50150 被占用**
当前环境注入了 `SERVER_PORT` 变量，启动时显式加 `--server.port=8080` 覆盖（`start-backend.bat` 已带）。

**3. 启动报 `Access denied for user 'root'@'localhost'`**
修改 `src/main/resources/application.yml` 中的 `spring.datasource.password`。

**4. 图片 / 认证材料显示不出来**
后端需在 8080 运行；前端 `vite.config.js` 已把 `/uploads` 代理到后端。直接访问
`http://localhost:8080/uploads/demo/student-card.svg` 可自检。

**5. 老师端提示「请先完成老师入驻认证」**
该账号还没有创建入驻资料，先在「入驻资料」页填写并保存。
