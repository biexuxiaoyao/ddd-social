package com.example.social.application.content;

import com.example.social.application.concurrence.CacheStore;
import com.example.social.application.concurrence.CacheTtls;
import com.example.social.application.concurrence.SimpleBloomFilter;
import com.example.social.application.concurrence.SingleflightLoader;
import com.example.social.domain.content.Comment;
import com.example.social.domain.content.CommentRepository;
import com.example.social.domain.content.Post;
import com.example.social.domain.content.PostRepository;
import com.example.social.domain.shared.ResourceNotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 动态详情查询（CQRS 查询侧）——热点内容 = 缓存三大问题的天然战场：
 * 明星官宣动态 → 百万 QPS 打同一 key：
 * ① 穿透（伪造 postId 攻击）→ 布隆过滤器拦截；
 * ② 击穿（热帖缓存过期瞬间）→ Singleflight 合并回源；
 * ③ 雪崩（热点批量过期）→ TTL 抖动。
 */
@Slf4j
@Service
public class ContentQueryService {

    private static final String EMPTY = "EMPTY";
    private static final Duration BASE_TTL = Duration.ofSeconds(30);

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final CacheStore cacheStore;
    private final SingleflightLoader<String, String> singleflightLoader;
    private final SimpleBloomFilter postIdBloom;
    private final ObjectMapper objectMapper;

    public ContentQueryService(PostRepository postRepository, CommentRepository commentRepository,
                               CacheStore cacheStore, ObjectMapper objectMapper) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.cacheStore = cacheStore;
        this.objectMapper = objectMapper;
        this.singleflightLoader = new SingleflightLoader<>();
        this.postIdBloom = new SimpleBloomFilter(1_000_000, 0.01);
    }

    /** 动态发布后登记布隆过滤器（发布事件触达处调用，此处查询侧懒登记亦可）。 */
    public void registerPostId(String postId) {
        postIdBloom.add(postId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getPostDetail(String postId) {
        // 防穿透：布隆"一定不存在"直接拒绝（伪造 ID 攻击打不到缓存与 DB）
        if (!postIdBloom.mightContain(postId)) {
            throw new ResourceNotFoundException("动态不存在: " + postId);
        }
        // 防击穿：Singleflight 合并回源
        String cached = singleflightLoader.load(postId, () -> {
            String hit = cacheStore.get("post:detail:" + postId).orElse(null);
            return EMPTY.equals(hit) ? null : hit;
        });
        if (cached != null) {
            return fromJson(cached);
        }
        Post post = postRepository.find(postId)
                .orElseThrow(() -> new ResourceNotFoundException("动态不存在: " + postId));
        Map<String, Object> detail = new TreeMap<>();
        detail.put("postId", post.getId());
        detail.put("authorId", post.getAuthorId());
        detail.put("content", post.getContent());
        detail.put("status", post.getStatus().name());
        detail.put("publishedAt", String.valueOf(post.getPublishedAt()));
        // 写缓存：TTL 抖动防雪崩
        try {
            String json = objectMapper.writeValueAsString(detail);
            cacheStore.put("post:detail:" + postId, json, CacheTtls.withJitter(BASE_TTL));
            return detail;
        } catch (Exception e) {
            log.warn("动态详情缓存写入失败", e);
            return detail;
        }
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> commentsOf(String postId) {
        List<Comment> roots = commentRepository.findRootsByPost(postId, 20);
        return roots.stream().map(root -> {
            Map<String, Object> node = Map.of(
                    "commentId", root.getId(),
                    "authorId", root.getAuthorId(),
                    "content", root.getContent(),
                    "replies", commentRepository.findRepliesByRoot(root.getId(), 20).stream()
                            .map(r -> Map.of("commentId", r.getId(), "authorId", r.getAuthorId(),
                                    "content", r.getContent(), "replyTo", String.valueOf(r.getReplyToUserId())))
                            .toList());
            return node;
        }).toList();
    }

    @SneakyThrows
    private Map<String, Object> fromJson(String json) {
        return objectMapper.readValue(json, Map.class);
    }
}
