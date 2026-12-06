package com.example.social.application.interaction;

import com.example.social.application.concurrence.IdempotentGuard;
import com.example.social.application.concurrence.ScoreBoard;
import com.example.social.domain.interaction.LikeRecord;
import com.example.social.domain.interaction.LikeRepository;
import com.example.social.domain.shared.DomainException;
import com.example.social.domain.trending.HotScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 互动应用服务——点赞的高并发三件套：
 * 1. 幂等：IdempotentGuard（重复点赞快速失败）+ LikeRecord 唯一键兜底；
 * 2. 计数投影：计数走缓存累加（不精确、最终一致），DB count 仅对账用——
 *    【高频计数不进聚合】是社交与电商的关键建模差异（计数走聚合会打爆乐观锁）；
 * 3. 热度计分：点赞 = 热榜 +3（HotScoreCalculator 领域规则）。
 */
@Service
@RequiredArgsConstructor
public class InteractionApplicationService {

    private final LikeRepository likeRepository;
    private final IdempotentGuard idempotentGuard;
    private final ScoreBoard trendingBoard;

    @Transactional
    public long like(String userId, String postId) {
        if (!idempotentGuard.tryBegin("like:" + userId + ":" + postId)) {
            throw new DomainException("已赞过该动态，请勿重复操作");
        }
        try {
            likeRepository.save(LikeRecord.create(userId, postId, java.time.Instant.now()));
            idempotentGuard.complete("like:" + userId + ":" + postId);
            trendingBoard.addScore(postId, HotScoreCalculator.likeDelta());
            return likeCount(postId);
        } catch (RuntimeException e) {
            idempotentGuard.fail("like:" + userId + ":" + postId);
            throw e;
        }
    }

    @Transactional
    public long unlike(String userId, String postId) {
        likeRepository.delete(userId, postId);
        trendingBoard.addScore(postId, -HotScoreCalculator.likeDelta());
        return likeCount(postId);
    }

    /** 计数投影：DB 精确 count（演示直查；生产 = 缓存计数 + 定时对账，见手册）。 */
    @Transactional(readOnly = true)
    public long likeCount(String postId) {
        return likeRepository.countByPost(postId);
    }

    @Transactional(readOnly = true)
    public boolean likedBy(String userId, String postId) {
        return likeRepository.find(userId, postId).isPresent();
    }
}
