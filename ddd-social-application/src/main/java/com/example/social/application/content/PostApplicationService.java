package com.example.social.application.content;

import com.example.social.application.concurrence.RateLimiter;
import com.example.social.application.concurrence.RateLimitRejectedException;
import com.example.social.application.integration.OutboxPort;
import com.example.social.domain.content.Comment;
import com.example.social.domain.content.CommentFactory;
import com.example.social.domain.content.CommentRepository;
import com.example.social.domain.content.ContentModerationPort;
import com.example.social.domain.content.Post;
import com.example.social.domain.content.PostFactory;
import com.example.social.domain.content.PostRepository;
import com.example.social.domain.shared.ResourceNotFoundException;
import com.example.social.domain.shared.event.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;

/**
 * 内容应用服务。
 *
 * 发帖用例的编排（社交系统最高频的写路径）：
 *   发帖频控(令牌桶,防刷) → 内容机审(防腐层,限流+熔断) → 工厂创建+发布
 *   → 本地消息表(通知推送/搜索索引,最终一致) → 领域事件(Feed扩散+热度计分,同事务)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostApplicationService {

    private final PostRepository postRepository;
    private final PostFactory postFactory;
    private final ContentModerationPort contentModerationPort;
    private final RateLimiter postRateLimiter;
    private final OutboxPort outboxService;
    private final DomainEventPublisher domainEventPublisher;

    @Transactional
    public String publish(String authorId, String content, String visibility) {
        // 1. 防刷频控：每用户发帖限流（key 粒度=用户；令牌桶容量 3/秒）
        if (!postRateLimiter.tryAcquire("post:" + authorId, 1)) {
            throw new RateLimitRejectedException("post:" + authorId);
        }
        // 2. 内容机审（防腐层：绿网/天御，熔断降级见 README）
        var result = contentModerationPort.review(authorId, content);
        if (!result.approved()) {
            log.warn("内容审核拒绝 authorId={} label={}", authorId, result.label());
            throw new com.example.social.domain.shared.DomainException("内容审核未通过: " + result.reason());
        }
        // 3. 聚合创建 + 发布（状态机 + 事件）
        Post post = postFactory.create(authorId, content,
                com.example.social.domain.content.Visibility.valueOf(visibility));
        post.publish(Instant.now());
        postRepository.save(post);
        // 4. 集成事件（推送系统/搜索索引）走本地消息表
        outboxService.append("social.post.published", Map.of(
                "postId", post.getId(), "authorId", authorId, "contentLength", content.length()));
        // 5. 领域事件（进程内：Feed 扩散 + 热度计分）
        domainEventPublisher.publishAll(post.pullDomainEvents());
        return post.getId();
    }

    @Transactional
    public void remove(String postId, String reason) {
        Post post = load(postId);
        post.remove(reason);
        postRepository.save(post);
        domainEventPublisher.publishAll(post.pullDomainEvents());
    }

    private Post load(String postId) {
        return postRepository.find(postId)
                .orElseThrow(() -> new ResourceNotFoundException("动态不存在: " + postId));
    }
}
