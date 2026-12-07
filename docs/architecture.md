# 架构说明

本文记录 TutorMall 的关键设计决策与取舍，供论文「系统设计」章节直接引用。

---

## 1. 角色与边界：为什么是三端而不是三套系统

平台上有三类人，诉求完全不同：

| 角色 | 核心诉求 | 数据视角 |
|---|---|---|
| 家长 | 快速找到靠谱老师、按次付费、孩子安全 | 只看自己的学员、订单、消息 |
| 家教老师（在校大学生） | 低成本证明「我是真的在读、真的能教」、灵活排课 | 只看自己的档案、课程、订单 |
| 管理员 | 控供给质量、控交易纠纷 | 全量可查、可干预 |

三者共用同一套用户、字典、订单与消息模型，拆成三个后端服务会造成大量重复代码与分布式事务问题，
因此采用**一套后端 + 三套前端路由与布局**：登录后按 `user_type` 动态下发路由，越权访问自动回到本角色首页。

`user_type` 只做粗粒度分流；管理端内部再用 `sys_role` + `sys_permission` 做菜单与按钮级权限，
避免把「管理员」当成一个不可再分的角色。

---

## 2. 为什么是单体 + 按业务域分包

21 张表、单人开发、无独立部署需求，拆微服务只会带来：

- 每个服务一套 pom / 配置 / 启动类；
- 跨服务调用要处理超时、重试、分布式事务（Seata），而业务本身只需要本地事务；
- 改一个 DTO 要跨模块发布，调试成本远高于收益。

因此选择**单模块 Spring Boot + 按业务域分包**（`module/student`、`module/teacher`、`module/order`…），
一个功能的 Controller / Service / Mapper / DTO / VO 都在同一目录，改需求只动一个目录。

**明确不引入**：Nacos、Spring Cloud Gateway、K8s、ShardingSphere、Seata、Elasticsearch、
XXL-Job、Sentinel、Spring StateMachine。理由统一写在第八节。

---

## 3. 数据建模的三个关键决策

### 3.1 家长与学员分离：`sys_user` + `student_profile`

家长是**付费与决策主体**，孩子是**实际受教对象**。一个家庭常有二孩，且同一家长的多个孩子年级、薄弱科目完全不同。

- 若把学生信息塞进 `sys_user`：一个家长要注册多个账号，订单归属混乱；
- 若把学生信息塞进订单快照：无法复用档案，每次下单都要重填。

因此独立 `student_profile` 表，`parent_id` 关联家长账号，约束「最多 5 个」，
第一个自动设为默认，删除默认学员时自动顺延，保证下单页永远有默认值。

### 3.2 老师按「在校大学生」建模

`teacher_profile` 的核心字段是 `school / major / enroll_year / grade_level / education_stage / is_normal_major / gaokao_score / advantage_desc`，
而不是职业教师的「教龄 / 职称 / 教师资格证」。

认证材料类型也随之调整：**学生证、学信网在线验证报告**是主证据，教师资格证只是可选项。
这直接决定了审核页要展示什么、审核员看什么。

### 3.3 审核状态与上架状态分离：`audit_status` 与 `status`

| 字段 | 取值 | 谁改 | 影响 |
|---|---|---|---|
| `audit_status` | 0 待审 / 1 通过 / 2 驳回 | 管理员 | 决定「能不能上架」 |
| `status` | 0 未上架 / 1 上架 | 管理员 / 审核结果 | 决定「家长能不能搜到」 |

两者独立的价值：老师被**下架**（如临时停课）不应回退审核结果；审核**通过**也不等于必须上架。
C 端搜索条件固定为 `audit_status = 1 AND status = 1`。

### 3.4 草稿与提交：用 `submit_time` 判空，不新增状态

老师可以分多次保存资料。如果「保存即进入待审核」，审核队列会被半成品淹没。

方案：保存不改审核状态，只写业务字段；`submit_time IS NULL` 即为草稿。
管理端审核列表固定加条件 `submit_time IS NOT NULL`，草稿天然不可见，无需新增 `-1` 草稿状态。

### 3.5 逻辑删除与唯一索引的冲突

所有表统一 `deleted` 逻辑删除，但 `teacher_subject` 上有唯一索引 `(teacher_id, subject_id, grade_id)`。
逻辑删除只把 `deleted` 置 1，行仍在表里，同一「科目-年级」再次保存会撞唯一索引。

三种解法对比：

| 方案 | 问题 |
|---|---|
| 唯一索引加入 `deleted` | 两条已删记录仍会互相冲突 |
| `deleted` 存时间戳 / ID | 需改全局逻辑删除配置，影响所有表 |
| **配置型从表物理删除** | ✅ 采用。定价是「全量覆盖」语义，无需留痕 |

因此 `TeacherSubjectMapper.deletePhysicallyByTeacherId` 用 `@Delete` 物理删除。
这个坑在答辩里很好讲：不是所有表都该逻辑删除，要按数据语义选。

---

## 4. 权限模型：三道防线

1. **路由/接口级**：Spring Security `requestMatchers` 白名单 + `anyRequest().authenticated()`；
2. **方法级**：`@PreAuthorize("hasRole('PARENT')")` / `hasAuthority('teacher:audit')`，
   角色标识与权限码在 `LoginUser#getAuthorities()` 中统一装配；
3. **数据归属级**：Service 内 `assertOwner()` / `getOwned()`，防止越权访问他人的学员、材料、订单。

只做前两道不够——接口级只能保证「是老师」，保证不了「是这条资料的老师」。

---

## 5. 缓存策略

| 数据 | 结构 | Key | 策略 |
|---|---|---|---|
| 科目 / 年级字典 | String(JSON List) | `tm:dict:subject`、`tm:dict:grade` | Cache Aside：读缓存 → 未命中查库回填（12h）；任何写操作后 `DEL` |
| 登录态 | String(JSON) | `tm:auth:login:{userId}` | TTL = token 有效期；登出删除 |
| Token 黑名单 | String | `tm:auth:blacklist:{jti}` | TTL = token 剩余有效期，过期自动清理 |
| 验证码 | String | `tm:captcha:sms:{scene}:{phone}` | 5 分钟 TTL，发送频控 60s |
| 老师周榜 | ZSet | `tm:rank:teacher:week:{yyyyWW}` | 浏览一次 `ZINCRBY 1`，保留 8 周 |
| 老师主页 | L1 Caffeine + L2 String | `tm:teacher:detail:{id}` | 本地 30s、Redis 5min + 抖动，写操作主动失效 |
| 接口限流 | String | `tm:rate:{api}:{身份}:{yyyyMMddHHmm}` | 固定窗口计数，60s 自然过期 |

**两级缓存的分工**：老师主页一次请求要查档案、认证材料、课程、时段、评价五处，
是典型的读多写少聚合接口。Caffeine 扛住单机热点（30 秒），Redis 负责跨实例共享（5 分钟 + 0~60 秒抖动防雪崩），
数据库只在前两级都未命中时才查。两级的失效时间故意不同：即便 Redis 删除失败，本地缓存 30 秒后也会自愈。

**缓存读取必须可降级**：`readOptionsCache` 用 try/catch 包住反序列化，失败时删 key 并回源数据库。
缓存是加速手段，不能成为故障源——这一点在开发期真实踩到过：
`stream().toList()` 返回不可变集合，被 Jackson 带类型信息序列化后无法反序列化，表现为「每两次读就有一次失败」。

---

## 6. 文件存储：先抽象，再接 MinIO

```java
public interface FileStorageService {
    StoredFile store(MultipartFile file, String bizType);
}
```

当前实现 `LocalFileStorageService`：按 `yyyy/MM` 分目录、UUID 重命名、扩展名白名单、10MB 上限，
返回 `/uploads/yyyy/MM/xxx.png`，由 `WebMvcConfig` 映射到磁盘目录。

接入 MinIO 时只需新增 `MinioFileStorageService` 并切换 Bean，业务代码零改动。
认证材料属于敏感数据，生产环境还应加「私有桶 + 预签名 URL + 有效期」，这一点写进论文的不足与展望。

---

## 7. 交易闭环（已实现）

### 7.1 订单状态机（11 状态 / 12 事件）

```
10 待支付 ──支付成功──> 20 已支付 ──老师确认──> 25 老师已确认 ──开始上课──> 30 上课中
   │                      │                        │                    │
   │超时/取消               │取消(≥24h全额退)          │取消(<24h扣20%)      │老师结束
   ▼                      ▼                        ▼                    ▼
70 已关闭 / 60 已取消      90 退款中 ──退款成功──> 100 已退款          40 待家长确认 ──确认/7天自动──> 50 已完成
```

实现方式：`OrderStatusEnum` 内置 `Map<OrderEvent, OrderStatus>` 允许表，
`OrderStateMachine.transition()` 统一做「校验合法性 → `WHERE status = #{from}` 的 CAS 更新 →
写 `order_status_log` → 发 Spring 事件 → 策略类承担副作用」。

不用 Spring StateMachine：配置成本高于收益，且自研版本更容易在论文里讲清楚。

### 7.2 防超卖三层

1. **唯一索引** `uk_teacher_slot (teacher_id, teach_date, start_time)`：杜绝重复排课；
   区间重叠（09:00-10:00 与 09:30-10:30）由 Service 层校验 + 老师维度分布式锁串行化。
2. **状态位 CAS**：`UPDATE teacher_schedule SET status=1, order_id=? WHERE id=? AND status=0`，
   `affectedRows == 0` 即抢失败，不做「查-判-改」。
3. **乐观锁 version**：改价、取消时段等非抢单场景带 `AND version = ?`，防更新丢失。

另加**锁定超时释放**：`status=1 AND lock_expire_time < now()` 每分钟刷回 0，避免用户放弃支付后时段永久占用。

### 7.3 幂等

| 场景 | 手段 |
|---|---|
| 下单 | 前端先取 `SETNX` 幂等 token，提交时 `DEL` 成功才放行，重复提交直接拒绝 |
| 支付回调 | 支付单状态前置校验（已成功直接返回）+ `pay_no` 唯一索引 |
| 评价 | `review.uk_order_id` 唯一索引兜底并发提交 |
| 收藏 | `uk_parent_teacher` 唯一索引，并发重复点击视为已收藏 |

### 7.4 退款规则与审核

- 距开课 **≥ 24 小时**：全额退；
- 距开课 **< 24 小时**：扣 20% 违约金，剩余退回；
- **老师拒单 / 取消**：一律全额退；
- 所有退款都要管理员审核：通过才真正到账并释放时段；驳回则按 `order_status_log` 里
  「进入退款中之前的状态」回滚，订单继续履约。

退款单与订单是两套状态，互不覆盖：`order.status = 90` 表示流程停在退款环节，
`refund.status` 表示退款处理进度（0 待审 / 1 退款中 / 2 成功 / 3 驳回）。

### 7.5 超时兜底：三重保障

| 机制 | 触发粒度 | 作用 |
|---|---|---|
| Redis ZSet 延迟队列 | 秒级 | 正常情况下准点关闭待支付订单；用 `ZREM` 返回值判重，多实例只消费一次 |
| 扫表任务 `@Scheduled` | 分钟级 | Redis 不可用或任务丢失时的兜底 |
| 锁定释放任务 | 分钟级 | `status=1 AND lock_expire_time < now()` 的时段强制回到可约 |

三者叠加的效果：即使 Redis 整个宕掉，时段也不会被永久占用——这是「宁可多扫一次表，
也不让用户看到永远约不上的时段」的取舍。

---

## 8. 可观测性与实时推送

### 8.1 操作日志：注解式埋点

`@Log(module="老师审核", operation="审核入驻申请")` 标注在写接口上，切面统一记录：
操作人、模块、操作、URI、IP、耗时、结果、请求参数（截断 2000 字符）。

三个关键取舍：
- **只记录写操作**：读接口不埋点，否则日志表会被列表刷新撑爆；
- **参数脱敏**：`password / confirmPassword / code` 等字段在序列化后正则替换为 `***`；
- **日志失败不影响业务**：入库包在 try/catch 里，最多丢一条日志，不让审核因为日志表锁而失败。

### 8.2 WebSocket 实时推送

浏览器 WebSocket 不能自定义请求头，因此 token 走查询参数 `?token=xxx`，
在 `HandshakeInterceptor` 阶段校验签名并把 `userId` 写入会话属性，后续按 `userId` 路由推送。

- 推送内容：`{type, id, messageType, title, content, unread}`；
- 消息先落库再推送，**离线用户不丢消息**，下次进入消息页仍能看到；
- 前端断线 5 秒后自动重连，页面卸载时主动关闭。

单机用 `ConcurrentHashMap<userId, session>` 维护在线连接；多实例需要换成 Redis 发布订阅，
这一点在「已知不足」里明确列出，避免答辩时被追问。

### 8.3 Excel 导出

EasyExcel 直接写 `HttpServletResponse` 输出流，不在内存里拼 `Workbook`：
- 单次导出上限 1 万条，防止误操作把整库拉出来；
- 时间字段在 SQL 里 `DATE_FORMAT` 成字符串，避免 LocalDate/LocalTime 的转换器缺失问题；
- 文件名用 `filename*=UTF-8''` 编码，中文文件名在浏览器端不会乱码。

---

## 9. 流量治理

### 9.1 限流：Redis + Lua 固定窗口

```lua
local current = redis.call('INCR', key)
if current == 1 then redis.call('EXPIRE', key, expire) end
return current > limit and 0 or 1
```

- 用 Lua 保证「自增 + 设过期」原子，避免 INCR 后进程挂掉导致 key 永不过期；
- 窗口 key 带 `yyyyMMddHHmm`，过期即自然清理，不需要额外清理任务；
- 限流组件自身异常时**放行**（fail-open），避免 Redis 抖动直接让全站登录不可用。

已知局限：固定窗口在分钟边界可能出现 2 倍突刺，生产环境应换滑动窗口或令牌桶——
这一点写在「已知不足」里。

### 9.2 热门排行：ZSet 周榜

浏览老师主页时 `ZINCRBY tm:rank:teacher:week:{yyyyWW} 1 teacherId`，
取榜时 `ZREVRANGE 0 N-1`。为什么不用 `ORDER BY view_count`：
周榜需要「本周」维度，而 `view_count` 是总量；用 ZSet 分桶后既能按周滚动，又不需要给浏览加写放大。
榜单为空时退化为按评分取前 N，保证首页不出现空白。

---

## 10. 明确不做的事（架构取舍，答辩可讲）

| 不引入 | 理由 |
|---|---|
| Nacos / 微服务拆分 | 21 张表单人项目，拆开全是胶水代码，工作量翻倍、收益为零 |
| K8s / ShardingSphere | 数据量与部署规模都用不上 |
| Elasticsearch | 老师量级在千级，`LIKE` + 索引足够；引入后要处理 binlog 同步，成本远大于收益 |
| XXL-Job | 只有 4 个定时任务，`@Scheduled` + Redis 延迟队列已够用，且延迟队列本身就是论文亮点 |
| Sentinel | 单体无服务间调用，限流用 Redis + Lua 已实现 |
| Spring StateMachine | 11 个状态的流转表 30 行代码即可表达，引入框架反而难维护 |
| 真实支付接入 | 需企业资质、备案域名、公网回调；本项目用「模拟支付 + 完整流水/退款模型」达到同等教学价值 |

**敢说「不用」比硬堆技术更能体现架构判断力**——前提是每一条都能给出量化理由。

---

## 11. 已知不足

1. 认证材料为本地存储且公开可访问，生产环境需私有桶 + 预签名 URL + 水印；
2. 老师审核目前是纯人工，未做「学信网接口核验」与「同一学校/学号重复注册」检测；
3. 支付为模拟实现，回调由前端触发；真实场景需验签、幂等表与对账文件；
4. WebSocket 会话存在单机内存，多实例部署需要 Redis 发布订阅；
5. 结算在订单完成时一次性入账，未做 T+7 冻结期与提现流程（相关表已随未实现功能一并移除）；
6. 限流为固定窗口，分钟边界存在临界突刺；未做全局限流与黑名单；
7. 老师主页缓存失效靠业务代码显式调用，新增写路径若忘记调用会出现最多 5 分钟的脏读；
8. 缓存未做热点探测与预热，冷启动时前几个请求仍会打到数据库。
