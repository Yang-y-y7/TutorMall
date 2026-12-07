# 任务清单（后续待办）

> 来源：共享任务《设计家教预约管理系统的功能与架构》的遗留项 + 工程实测缺口核对；
> 2026-10-18 二次导入：共享页 `JIX4rXpJ6rsGUzLIeTnk2g`（含 UI 方案 v2 交付）的落地缺口。
> 工程根目录：`Teacher-manage`（TutorMall），P0–P3 主链路已完成，以下为尚未落地的部分。
> 2026-10-18 变更：应需求方要求**整体移除优惠券模块**（前后端、表、脚本、文档），相关任务与验收项一并删除。
> 状态标记：`[ ]` 未开始 · `[~]` 进行中 · `[x]` 已完成

---

## 零、UI 方案 v2 落地（新增 · 设计已完成、代码未落地）

> 设计方案：[`ui-design.md`](ui-design.md) v2（可交付开发）· 原型：[`ui-mockup.html`](ui-mockup.html)
> 实测缺口：`frontend/src/styles/index.css` 仅 49 行，仍是 Element Plus 默认灰（`#f5f7fa` / `#303133`）；
> 全工程 `grep "0F766E"` 零命中；`frontend/src/components` 只有 `EChart.vue` 一个组件。
> 即设计文档与原型只是「图纸」，36 个 `.vue` 页面一处都没按新令牌改过。
>
> **落地状态（2026-10-18 当日完成）**：1–5 已全部实现并通过构建 + 接口实测。
> 新增 `styles/tokens.css` + `styles/element-overrides.css`（main.js 按 tokens → overrides → index.css 引入）；
> 新增组件 `TeacherCard / WeekStrip / CertBadge / OrderStatusTag` 与常量 `constants/order-status.js`；
> 重写页面：家长端（搜索 / 老师主页 / 订单）、老师端（工作台 / 周视图拖选排课 / 分步入驻）、管理端（布局 / 看板 / 审核队列）、登录页；
> 后端 `TeacherAuditItemVO` 增加 `certThumbs`（行内缩略图，免 N+1）；其余 14 个页面旧色值全部 sed 替换为设计令牌。
> 遗留小项：老师工作台「可提余额」依赖 `profile.balance`，当前 VO 未返回，恒为 ¥0.00（待提现任务接入）；排课旧列表视图已删除，仅保留周视图。

| # | 任务 | 优先级 | 验收要点 |
|---|---|---|---|
| 1 | 设计令牌 + Element Plus 主题覆盖（tokens.css / element-overrides.css / `.u-display` 衬线类） | P0 | 三端底色与主色统一，无 Element 默认蓝 |
| 2 | 核心组件：老师卡 / 周历条 / 认证印章徽章 / 订单状态标签 | P0 | 同一订单状态三端同色，组件零硬编码色值 |
| 3 | 家长端重构：搜索页（左筛选+右两列）/ 主页三栏+sticky 下单卡 / 下单确认 720 单列 / 订单 Tab 角标 | P0 | 1440px 三区同屏，下单不跳页 |
| 4 | 老师端：工作台（今日课程时间轴 + 收入卡）/ 周视图拖选排课 / 分步入驻 | P1 | 首屏不滚动见今日课程与收入 |
| 5 | 管理端：深墨导航 + 指标卡 + 双色图表 + 审核队列表格行内操作 | P1 | 图表不超两色，审核全程不开抽屉 |

---

## 一、按优先级排序

### P0 · 老师端钱包与提现闭环 `[ ]`
- **缺口**：`withdraw_record` 表已随未实现功能一并移除（建表语句保留在 `sql/backup/` 的备份里），`teacher_profile.balance` 与 `TeacherProfileMapper.increaseIncome` 已在，但**没有提现接口、没有老师端钱包页**；全工程搜不到 `withdraw` 的 Java / Vue 实现。
- **要做**：申请提现接口（余额校验 + Redisson 锁防并发超额）、我的提现记录分页、管理端提现审核（通过则扣减余额，驳回不回滚冻结额）、老师端钱包页面（可提余额 / 冻结额 / 流水）。
- **验收**：并发两次提交提现，合计金额不超过可提余额；提现单状态与余额变动严格一一对应。

### P1 · Docker Compose 一键部署 `[ ]`
- **缺口**：工程根目录无 `Dockerfile`、无 `docker-compose.yml`。
- **要做**：后端多阶段构建（Maven → JDK17 运行镜像）；前端 `npm run build` 产物交给 nginx；`docker-compose.yml` 编排 mysql8 + redis7 + backend + nginx，挂载初始化 SQL、持久化 `uploads/` 与 MySQL 数据卷，配置健康检查与启动依赖顺序。
- **验收**：`docker compose up -d` 后三端可访问，`scripts/e2e-*.sh` 在容器环境下跑通。

### P1 · 压测与性能基线报告 `[ ]`
- **缺口**：`README.md` 的「后续计划」中列为可选，尚无数据。
- **要做**：压三条链路——老师列表/主页查询（多级缓存命中前后对照）、下单抢时段（CAS 防超卖）、看板聚合；输出 QPS、P95/P99、错误率、缓存命中率。环境无 JMeter 时用 Node 并发脚本（`scripts/` 已有并发用例可扩展）。
- **验收**：报告含「开缓存 / 关缓存」对照组，结论可复现，可直接放进论文性能章节。

### P2 · 限流升级为滑动窗口 / 令牌桶 `[ ]`
- **缺口**：`RateLimitAspect` 为固定窗口（Redis INCR + 过期），分钟边界存在双倍突刺——README 已如实标注该风险。
- **要做**：改滑动窗口（ZSet 按时间戳计数）或令牌桶（Lua 原子扣减），`@RateLimit` 注解签名保持不变，业务代码零改动。
- **验收**：同一 key 在窗口边界连打两轮，实际放行数不超过 `limit`；README 风险说明同步更新。

### P2 · 站内信批量已读与未读数角标 `[x]`
- **原缺口**：WebSocket 推送与站内信表已就绪，缺批量已读与未读角标。
- **实测结论（2026-10-18 复核）**：已全部落地，任务关闭——后端 `MessageController` 有 `GET /api/messages/unread-count`、`POST /api/messages/{id}/read`、`POST /api/messages/read-all`；前端 `api/interaction.js` 封装 `getUnreadCount` / `markAllRead`，`stores/message.js` 维护未读数，三套 `layout` 均渲染 99+ 角标，`useMessageSocket.js` 收到推送自增，`views/common/message/index.vue` 有「全部标为已读（n）」按钮。
- **遗留可选**：按 id 列表批量已读（当前只有单条已读 + 全部已读，业务上够用）。

---

## 二、答辩材料补强（可选）

- 核心链路时序图：下单支付、老师接单上课结课、退款审核。
- 数据库 ER 图与索引说明（`sql/schema.sql` 已有表结构，需出图）。
- 技术选型对照表：为什么单体不分微服务（`docs/architecture.md` 已有论述，需提炼成表）。

---

## 三、已知但暂不处理的点

| 点 | 说明 |
|---|---|
| 支付为模拟支付 | `PayProperties` 走本地模拟回调，未接真实支付网关；毕设范围内够用，接真网关需补签名验签与对账。 |
| 图片存本地 `uploads/` | 未接对象存储；容器化部署时用卷挂载，生产建议换 OSS/MinIO。 |
