# ddd-social · 高活跃社交 App 教学案例

> 以 DDD 四层架构实现的高活跃社交应用：**内容（动态/评论）→ Feed 混合推拉时间线 → 互动（点赞幂等/计数投影）→ 热榜（计分/TopN）**，社交系统四大高并发命题（推拉模式、计数一致性、游标分页、热点缓存）全部落在可运行代码上。
>
> 技术栈：Java 17 · Spring Boot 3.5 · JPA + H2 · JUC 手写并发组件 · ConcurrentSkipListMap 迷你 ZSet · Kafka/Redis 可切换适配
>
> 三域对照系列：《ddd-ecommerce 电商》《ddd-erp 业财 ERP》《ddd-credit 信贷》《ddd-social 社交》——同构五模块。

## 0. 业务全景与上下文

| 上下文 | 聚合/投影 | 核心规则 |
|---|---|---|
| user | 无聚合（事务脚本） | 资料类：字段多规则少 |
| relation | 无聚合（事务脚本） | 关注/取关：不能自关注/重复关注；唯一键兜底 |
| content | Post / Comment 聚合 | 状态机 DRAFT→PUBLISHED→REMOVED；内容不变量；机审防腐层 |
| feed | **InboxItem 投影**（不是聚合！） | 推拉路由（粉丝数阈值）；两路归并；游标分页 |
| interaction | LikeRecord 实体 | 幂等键(userId+postId)；**计数是投影不进聚合** |
| trending | 投影 | 热度分=赞×3+评×5+浏览×1；TopN |

## 1. 建模决策表（社交系统怎么取舍）

| 场景 | 复杂度 | 选择 | 理由 |
|---|---|---|---|
| 动态/评论 | ★★★ | DDD 聚合 | 状态机+内容不变量值得建模 |
| Feed 收件箱 | ★★★★ | **投影（非聚合）** | 是事件的物化视图，为查询性能而生——"投影不是聚合"是本项目的核心教学点 |
| 点赞计数 | ★★★★ | **计数投影** | 高频计数进聚合会打爆乐观锁——与电商订单的关键建模差异 |
| 关注关系 | ★ | 事务脚本 | 高频、规则稀疏，聚合化收益低于成本 |
| 推/拉路由 | ★★★★ | **策略模式** | 阈值可配置，混合模式可演进 |
| 热度计分 | ★★ | 纯函数+组件 | 计分规则是领域知识（HotScoreCalculator），TopN 是通用组件（ScoreBoard） |

## 2. Feed 混合推拉（本项目的灵魂，详见 docs/high-concurrency-handbook.md）

```
发布动态 → PostPublishedEvent
  ├─ 作者粉丝数 < 阈值 → 推模式：写粉丝收件箱（写扩散）
  └─ 作者粉丝数 ≥ 阈值 → 拉模式：不写扩散，读时拉作者发件箱
读时间线 → TimelineService：推路(收件箱) + 拉路(大V发件箱) 归并去重
        → 游标分页（Base64 游标 + 超取一条判 hasNext）
```

## 3. 高并发场景映射（全部有代码+单测）

| 问题 | 场景落点 | 组件 |
|---|---|---|
| 发帖防刷 | 令牌桶按用户限流 → 429 | TokenBucketRateLimiter |
| 内容机审 | 审核服务限流+熔断+敏感词 | MockContentModerationAdapter |
| 热帖缓存三问题 | 明星动态详情页 | SimpleBloomFilter+Singleflight+CacheTtls |
| 点赞防重 | 幂等键(userId:postId) 双保险 | IdempotentGuard + 唯一索引 |
| 计数一致性 | 明细为事实、计数为投影、对账兜底 | LikeRepository.count |
| 大V发帖削峰 | 本地消息表 → 异步扩散/推送/搜索 | OutboxService（与电商/信贷同构） |
| 热榜重算 | 跳表计分板 + 分布式锁保护重算 | ScoreBoard（JUC 教学） |
| 深分页 | 游标替代 offset（防重复跳条） | CursorCodec |

## 4. 快速开始

```bash
mvn clean test                 # 35/35（含迁移的并发组件 20 个）
mvn spring-boot:run -pl ddd-social-bootstrap
# H2 控制台 http://localhost:8083/h2-console（JDBC: jdbc:h2:mem:social）
```

## 5. API 演示（种子数据已内置）

```bash
# 时间线（混合模式：大V拉2条 + 普通人推1条）
curl -s "localhost:8083/api/feed/U001"
# 游标翻页
curl -s "localhost:8083/api/feed/U001?limit=2"        # 拿 nextCursor
curl -s "localhost:8083/api/feed/U001?cursor=<上一步nextCursor>&limit=2"
# 点赞（重复点赞 → 400）
curl -s -X POST "localhost:8083/api/posts/P3/like?userId=U001"
# 评论 → 热榜 +5
curl -s -X POST localhost:8083/api/posts/P3/comments -H 'Content-Type: application/json' \
  -d '{"authorId":"U004","content":"同感！"}'
curl -s "localhost:8083/api/trending/top?n=10"
# 内容安全（敏感词 → 400；可观察熔断：social.demo.moderation.fail=true）
curl -s -X POST localhost:8083/api/posts -H 'Content-Type: application/json' \
  -d '{"authorId":"U001","content":"这是敏感词测试"}'
# 发帖频控：快速连发 4 次，第 4 次 → 429
```

## 6. 文档

- 推拉模式/计数系统/游标分页/热榜/防刷手册：[docs/high-concurrency-handbook.md](docs/high-concurrency-handbook.md)
- DDD→SDD→TDD 闭环（US-FEED-001 混合推拉，含真实分页边界 bug 修复实录）：[docs/sdd-tdd-workflow.md](docs/sdd-tdd-workflow.md)
- Kafka vs RocketMQ：[docs/kafka-vs-rocketmq.md](docs/kafka-vs-rocketmq.md)
- Java 专家知识地图：[docs/java-expert-knowledge-map.md](docs/java-expert-knowledge-map.md)

## 7. 验证记录

- ✅ 35/35 测试通过（领域 15：推拉路由/归并去重/游标无重复/动态状态机/评论两级；并发组件 20）
- ✅ 冒烟：HYBRID 时间线（大V拉+普通人推）→ 游标翻页 → 点赞幂等 → 热榜 8 分 → 敏感词 400 → 新动态推扩散 → 频控 429
- 🐛 冒烟/测试实录修复：分页"恰好 limit 条"hasNext 判定 bug（超取一条法）、种子 ID 格式不一致
