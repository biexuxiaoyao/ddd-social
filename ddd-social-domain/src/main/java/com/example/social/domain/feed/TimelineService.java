package com.example.social.domain.feed;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 时间线领域服务——社交系统的核心算法。
 *
 * 混合推拉的读取流程：
 * 1. 取我关注的人（RelationReader）；
 * 2. 对每个作者按其粉丝数路由：PUSH 作者 → 读我的收件箱；PULL 作者（大V）→ 拉其最近动态；
 * 3. 两路结果按 score（发布时间）归并去重，截取 limit+1 条；
 * 4. 多出的 1 条用于计算下一页游标（hasNext），游标 = 末条的 (score, postId)。
 *
 * 为什么游标分页而不是 offset 分页？
 * Feed 是"持续插入"的数据流，offset 会因新数据插入导致重复/跳条；
 * 游标（最后一条的 score）天然不受插入影响——这也是大V粉丝列表的标准做法。
 */
public class TimelineService {

    private final RelationReader relationReader;
    private final InboxRepository inboxRepository;
    private final PostReader postReader;
    private final FeedRoutingStrategy routingStrategy;

    /** 拉模式端口：读取作者的最近动态（score=发布时间毫秒）。 */
    public interface PostReader {
        List<FeedItem> recentPosts(String authorId, Long beforeScore, int limit);
    }

    public TimelineService(RelationReader relationReader, InboxRepository inboxRepository,
                           PostReader postReader, FeedRoutingStrategy routingStrategy) {
        this.relationReader = relationReader;
        this.inboxRepository = inboxRepository;
        this.postReader = postReader;
        this.routingStrategy = routingStrategy;
    }

    public FeedPage timeline(String userId, Long beforeScore, int limit) {
        List<String> followees = relationReader.followeesOf(userId);
        // 分组：哪些作者走推（读收件箱）、哪些走拉（读其发件箱）
        List<String> pushAuthors = new ArrayList<>();
        List<String> pullAuthors = new ArrayList<>();
        Map<String, FeedMode> modeByAuthor = new HashMap<>();
        for (String authorId : followees) {
            FeedMode mode = routingStrategy.decide(authorId, relationReader.followerCountOf(authorId));
            modeByAuthor.put(authorId, mode);
            if (mode == FeedMode.PUSH) {
                pushAuthors.add(authorId);
            } else {
                pullAuthors.add(authorId);
            }
        }
        List<FeedItem> merged = new ArrayList<>();
        // 分页关键技巧：每个来源【超取一条】（limit+1），才能可靠判断"是否还有下一页"
        int fetchSize = limit + 1;
        // 推模式：读收件箱投影（一次查询，作者不限）
        inboxRepository.pageByOwner(userId, beforeScore, fetchSize).forEach(item ->
                merged.add(new FeedItem(item.getPostId(), item.getAuthorId(), item.getScore(), item.getCreatedAt())));
        // 拉模式：大V作者逐个拉取（真实系统并发拉取+归并；演示串行）
        for (String authorId : pullAuthors) {
            merged.addAll(postReader.recentPosts(authorId, beforeScore, fetchSize));
        }
        // 归并：score 降序 + 按 postId 去重（推拉双路可能重叠）
        merged.sort(Comparator.comparingLong(FeedItem::score).reversed());
        List<FeedItem> distinct = new ArrayList<>();
        var seen = new java.util.HashSet<String>();
        for (FeedItem item : merged) {
            if (seen.add(item.postId()) && distinct.size() < limit + 1) {
                distinct.add(item);
            }
        }
        // 组装页：多取的 1 条转为下一页游标
        boolean hasNext = distinct.size() > limit;
        List<FeedItem> pageItems = hasNext ? distinct.subList(0, limit) : distinct;
        FeedItem last = pageItems.isEmpty() ? null : pageItems.get(pageItems.size() - 1);
        FeedMode pageMode = pullAuthors.isEmpty() ? FeedMode.PUSH
                : (pushAuthors.isEmpty() ? FeedMode.PULL : FeedMode.HYBRID);
        return new FeedPage(pageItems,
                hasNext && last != null ? last.score() : null,
                hasNext && last != null ? last.postId() : null,
                pageMode);
    }
}
