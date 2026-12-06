# 开发流程：DDD → SDD → TDD（社交项目示例：「混合推拉时间线」US-FEED-001）

> ERP 版示例见 ddd-erp/docs/sdd-tdd-workflow.md；信贷版见 ddd-credit。

## 阶段一：DDD 建模产出

```
领域事件：动态已发布 → (扩散) → 评论已创建 → 点赞已增加 → ...
聚合：    Post(动态) Comment(评论)          ← 规则与状态机
投影：    InboxItem(收件箱) 计数 热榜        ← 查询性能载体，不是聚合！
策略：    FeedRoutingStrategy(推/拉路由)
领域服务：TimelineService(两路归并)
决策：    高频计数不进聚合；关注关系不建聚合（规则稀疏）
```

## 阶段二：SDD 规格（US-FEED-001 混合推拉时间线）

| 编号 | 规格 |
|---|---|
| 接口契约 | `GET /api/feed/{userId}?cursor=&limit=` → `{items, nextCursor, hasNext, mode}` |
| BR-F1 | 作者粉丝数 < 阈值 → PUSH；否则 PULL（阈值可配置） |
| BR-F2 | 时间线 = PUSH 作者走收件箱 + PULL 作者走发件箱，按 score 归并去重 |
| BR-F3 | 游标 = 末条 (score, postId)；翻页严格 score < cursor；无重复无遗漏 |
| BR-F4 | hasNext 判定：来源超取一条（fetch limit+1） |
| AC-1 | Given 关注大V(3粉丝)+普通人 When 拉时间线 Then mode=HYBRID 且按时间排序 |
| AC-2 | Given 3 条内容 limit=2 When 翻页 Then 第一页2条+游标，第二页1条，hasNext=false |
| AC-3 | Given 两页内容 When 合并 Then postId 无重复 |

## 阶段三：TDD 映射（测试名=规格名）

| 规格 | 测试（ddd-social 真实测试类） |
|---|---|
| BR-F1 | `FeedRoutingStrategyTest.粉丝少于阈值走推模式` / `粉丝达到阈值走拉模式` |
| BR-F2/AC-1 | `TimelineServiceTest.混合模式归并_推拉两路按时间排序去重` |
| BR-F3/AC-2/AC-3 | `TimelineServiceTest.游标翻页_无重复无遗漏` |
| BR-F4 | 同上（修复实录：只取 limit 条无法判 hasNext → 超取一条） |
| 边界 | `TimelineServiceTest.未关注任何人_时间线为空` |

> 教学彩蛋：BR-F4 是冒烟阶段被测试抓出的真实边界 bug——"恰好 limit 条"时 hasNext 永远 false。
