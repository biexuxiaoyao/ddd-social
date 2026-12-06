package com.example.social.domain.feed;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 时间线领域服务测试：混合推拉归并 + 游标翻页无重复。
 * 全程 fake 仓储——领域算法不依赖任何框架与真实存储。
 */
class TimelineServiceTest {

    private final Map<String, List<InboxItem>> inbox = new HashMap<>();
    private final Map<String, List<FeedItem>> authorPosts = new HashMap<>();
    private final Map<String, List<String>> followees = new HashMap<>();
    private final Map<String, Integer> followerCounts = new HashMap<>();

    private TimelineService service() {
        return new TimelineService(
                new RelationReader() {
                    @Override
                    public List<String> followeesOf(String userId) {
                        return followees.getOrDefault(userId, List.of());
                    }

                    @Override
                    public List<String> followersOf(String authorId) {
                        return List.of();
                    }

                    @Override
                    public int followerCountOf(String authorId) {
                        return followerCounts.getOrDefault(authorId, 0);
                    }
                },
                new InboxRepository() {
                    @Override
                    public void save(InboxItem item) {
                    }

                    @Override
                    public void deleteByOwnerAndPost(String ownerUserId, String postId) {
                    }

                    @Override
                    public List<InboxItem> pageByOwner(String ownerUserId, Long beforeScore, int limit) {
                        return inbox.getOrDefault(ownerUserId, List.of()).stream()
                                .filter(i -> beforeScore == null || i.getScore() < beforeScore)
                                .sorted((a, b) -> Long.compare(b.getScore(), a.getScore()))
                                .limit(limit).toList();
                    }

                    @Override
                    public long countByOwner(String ownerUserId) {
                        return inbox.getOrDefault(ownerUserId, List.of()).size();
                    }
                },
                (authorId, beforeScore, limit) -> authorPosts.getOrDefault(authorId, List.of()).stream()
                        .filter(p -> beforeScore == null || p.score() < beforeScore)
                        .sorted((a, b) -> Long.compare(b.score(), a.score()))
                        .limit(limit).toList(),
                new FeedRoutingStrategy(3));
    }

    @Test
    void 混合模式归并_推拉两路按时间排序去重() {
        // 关注：U002 大V（3 粉丝 → 拉模式）、U003 普通人（推模式）
        followees.put("U001", List.of("U002", "U003"));
        followerCounts.put("U002", 3);
        followerCounts.put("U003", 0);
        // U003 的动态推到了 U001 的收件箱
        inbox.put("U001", List.of(InboxItem.create("U001", "P-普通", "U003", 1000L, Instant.ofEpochMilli(1000))));
        // U002 大V动态只在其发件箱（未扩散）
        authorPosts.put("U002", List.of(
                new FeedItem("P-大V1", "U002", 3000L, Instant.ofEpochMilli(3000)),
                new FeedItem("P-大V2", "U002", 2000L, Instant.ofEpochMilli(2000))));
        FeedPage page = service().timeline("U001", null, 10);
        assertEquals(FeedMode.HYBRID, page.mode());
        assertEquals(3, page.items().size());
        assertEquals("P-大V1", page.items().get(0).postId());
        assertEquals("P-大V2", page.items().get(1).postId());
        assertEquals("P-普通", page.items().get(2).postId());
    }

    @Test
    void 游标翻页_无重复无遗漏() {
        followees.put("U001", List.of("U002"));
        followerCounts.put("U002", 3);
        authorPosts.put("U002", List.of(
                new FeedItem("P1", "U002", 5000L, Instant.ofEpochMilli(5000)),
                new FeedItem("P2", "U002", 4000L, Instant.ofEpochMilli(4000)),
                new FeedItem("P3", "U002", 3000L, Instant.ofEpochMilli(3000))));
        FeedPage page1 = service().timeline("U001", null, 2);
        assertEquals(2, page1.items().size());
        assertTrue(page1.hasNext());
        FeedPage page2 = service().timeline("U001", page1.nextCursorScore(), 2);
        assertEquals(1, page2.items().size());
        assertEquals("P3", page2.items().get(0).postId());
        // 两页合并无重复
        var ids = new java.util.HashSet<String>();
        page1.items().forEach(i -> ids.add(i.postId()));
        page2.items().forEach(i -> assertFalse(!ids.add(i.postId())));
        assertFalse(page2.hasNext());
    }

    @Test
    void 未关注任何人_时间线为空() {
        FeedPage page = service().timeline("U999", null, 10);
        assertEquals(0, page.items().size());
        assertFalse(page.hasNext());
        assertEquals(FeedMode.PUSH, page.mode());
    }
}
