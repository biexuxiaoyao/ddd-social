package com.example.social.application.feed;

import com.example.social.domain.content.event.PostPublishedEvent;
import com.example.social.domain.feed.FeedMode;
import com.example.social.domain.feed.FeedRoutingStrategy;
import com.example.social.domain.feed.InboxItem;
import com.example.social.domain.feed.InboxRepository;
import com.example.social.domain.feed.RelationReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Feed 扩散事件监听器——推拉模式的执行点：
 * 动态发布 → 按作者粉丝数路由：
 *   PUSH（普通作者）→ 同事务写粉丝收件箱（写扩散）；
 *   PULL（大V）→ 不做任何写扩散（读时聚合），仅打点日志。
 * 真实大V百万粉丝时，此处的"同事务"会退化为 outbox+异步扩散任务（削峰），见 README。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FeedEventHandler {

    private final FeedRoutingStrategy routingStrategy;
    private final RelationReader relationReader;
    private final InboxRepository inboxRepository;

    @EventListener
    @Transactional
    public void onPostPublished(PostPublishedEvent event) {
        FeedMode mode = routingStrategy.decide(event.getAuthorId(),
                relationReader.followerCountOf(event.getAuthorId()));
        if (mode == FeedMode.PULL) {
            log.info("[FEED-PULL] 大V动态不做写扩散 postId={} authorId={}", event.getPostId(), event.getAuthorId());
            return;
        }
        // 推模式：写扩散到每个粉丝的收件箱（粉丝少，写放大可控）
        long score = event.getPublishedAt().toEpochMilli();
        for (String followerId : relationReader.followersOf(event.getAuthorId())) {
            inboxRepository.save(InboxItem.create(followerId, event.getPostId(),
                    event.getAuthorId(), score, event.getPublishedAt()));
        }
        log.info("[FEED-PUSH] 推模式扩散完成 postId={} authorId={} 粉丝数={}",
                event.getPostId(), event.getAuthorId(), relationReader.followerCountOf(event.getAuthorId()));
    }
}
