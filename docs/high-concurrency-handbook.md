# 高并发手册（社交版）——推拉模式 · 计数系统 · 游标分页 · 热榜

> 与 ERP/信贷版手册互为补充；本版聚焦社交系统四大特色问题。

## 1. Feed 流推拉模式（社交系统第一架构题）

### 三种模式对比

| 模式 | 写路径 | 读路径 | 适用 | 缺陷 |
|---|---|---|---|---|
| 推模式（写扩散） | 发布时写 N 份到粉丝收件箱 | 读自己的收件箱，一次查询 | 普通用户（粉丝少） | **大V写爆炸**：百万粉丝=百万次写 |
| 拉模式（读扩散） | 只写自己的发件箱 | 读时聚合 N 个关注者的动态 | 大V | 读放大：关注 1000 人要归并 1000 路 |
| **混合模式** | 普通人推、大V不推 | 大V部分实时拉取 | 工业主流（微博/Instagram） | 路由边界要维护、两路归并要去重 |

### 本项目落地（ddd-social）
- 路由：`domain/feed/FeedRoutingStrategy`——作者粉丝数 < 阈值 → PUSH（阈值生产为 10 万级，演示用 3）
- 扩散：`application/feed/FeedEventHandler`——监听 PostPublishedEvent，推模式同事务写粉丝收件箱
- 归并：`domain/feed/TimelineService`——两路结果按 score 归并去重，游标翻页
- **大V发帖削峰**：真实百万粉丝场景，推扩散改为 outbox + 异步扩散任务（本项目 outbox 组件直接复用）；收件箱存储生产为 Redis List/ZSET + 定期清理（只保留最近 N 条）

### 演进话题（面试）
- 收件箱用 Redis ZSET（score=时间戳）如何分页？ZREVRANGEBYSCORE
- 大V读时拉取慢怎么办？大V动态单独缓存（热点内容）
- 被拉黑/取关后收件箱怎么办？读时过滤 vs 写时清理的权衡
- 定时清理：收件箱只保留最近 3000 条（再老走拉模式兜底）

## 2. 计数系统（点赞数为什么可以不精确）

- **建模决策**：高频计数不进聚合！点赞走聚合 → 每次点赞 update 聚合 → 乐观锁冲突率飙升。
  计数是【投影】：独立存储（Redis INCR / 计数表），与事实表（t_like）最终一致。
- 三层结构：`t_like` 明细（事实，可对账）→ Redis 计数（热点读）→ 定时对账任务修正漂移
- 展示口径："123万+" 这种模糊展示本质是允许计数漂移的业务化表达
- 本项目：`LikeRepository.countByPost`（对账源）+ `ScoreBoard`（热度投影）——生产将 count 换 Redis INCR + 对账 job
- 面试：点赞要不要事务？→ 明细写入+计数增加不必同事务（计数可由明细重算）；但明细必须唯一索引幂等

## 3. 游标分页（为什么 Feed 不能用 offset）

- Feed 是持续插入的数据流：offset=10 在新数据插入后指向的是"上一刻的第 11 条"→ 重复/跳条
- 游标 = 最后一条的 (score, postId)：`WHERE score < :cursor ORDER BY score DESC LIMIT n`，与插入无关
- 本项目：`CursorCodec`（Base64 编码防伪造）+ 查询侧 `score < before` + **超取一条判断 hasNext**（分页边界技巧，冒烟实录修复）
- 大V粉丝列表百万级同理：游标 + 每页 5000 封顶
- 面试：游标为什么不能跳页？→ 游标是"位置"不是"序号"，跳页需求用"页码+快照"方案（成本高）

## 4. 热点内容 = 缓存三大问题现场

明星官宣动态 → 单 key 百万 QPS：
1. 穿透（伪造 ID 攻击）→ 布隆过滤器（`SimpleBloomFilter`，发布时登记 postId）
2. 击穿（热帖缓存过期瞬间）→ Singleflight 合并回源（`SingleflightLoader`）
3. 雪崩 → TTL 抖动（`CacheTtls.withJitter`）
落点：`ContentQueryService.getPostDetail`——与信贷黑名单适配器互为印证（一个保护"查不存在"，一个保护"查超热"）

## 5. 热榜设计

- 计分规则（领域规则，纯函数）：点赞×3 + 评论×5 + 浏览×1（评论是深度互动权重更高）
- 结构：Redis ZSET（ZINCRBY 加分 / ZREVRANGE TopN / ZREMRANGEBYSCORE 衰减）
- 衰减：每小时重算 `score × 0.9^(age_hours)`——分布式锁保护重算任务（防多实例重算打架）
- 本项目：`ScoreBoard`（ConcurrentSkipListMap 迷你 ZSet，JUC 教学）+ `HotScoreCalculator`
- 面试：微博热搜为什么"爆"词条增长异常？→ 计分异常检测（滑动窗口增速告警→人工确认）

## 6. 防刷与频控

- 发帖频控：令牌桶按用户维度（`postRateLimiter.tryAcquire("post:"+userId)`）→ 429
- 点赞防重：IdempotentGuard + t_like 唯一键（userId+postId）双保险
- 进阶：点赞去重用"布隆+短 TTL 缓存"扛峰值；恶意账号风控（设备指纹/行为序列）是独立风控域
