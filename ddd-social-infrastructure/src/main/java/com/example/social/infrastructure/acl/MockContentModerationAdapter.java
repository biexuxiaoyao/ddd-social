package com.example.social.infrastructure.acl;

import com.example.social.application.concurrence.RateLimiter;
import com.example.social.application.concurrence.RateLimitRejectedException;
import com.example.social.domain.content.ContentModerationPort;
import com.example.social.infrastructure.concurrence.breaker.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

/**
 * 内容安全防腐层（模拟阿里绿网/腾讯天御）：
 * 1.【限流】内容安全按量计费——令牌桶保护调用配额；
 * 2.【熔断】审核服务抖动时快速失败；降级策略：转"先发后审"异步队列（README）；
 * 3. 敏感词命中（演示：包含"敏感词"字样）→ 拒绝发布；
 * social.demo.moderation.fail=true 模拟审核服务故障。
 */
@Slf4j
@Component
public class MockContentModerationAdapter implements ContentModerationPort {

    private static final List<String> BLOCK_WORDS = List.of("敏感词", "违禁内容");

    private final CircuitBreaker circuitBreaker = new CircuitBreaker("content-moderation", 3, Duration.ofSeconds(30));
    private final RateLimiter rateLimiter = new com.example.social.infrastructure.concurrence.ratelimit.TokenBucketRateLimiter(5, 2);
    private final boolean simulateFailure;

    public MockContentModerationAdapter(@Value("${social.demo.moderation.fail:false}") boolean simulateFailure) {
        this.simulateFailure = simulateFailure;
    }

    @Override
    public ModerationResult review(String authorId, String content) {
        if (!rateLimiter.tryAcquire("moderation", 1)) {
            throw new RateLimitRejectedException("moderation");
        }
        return circuitBreaker.execute(() -> {
            if (simulateFailure) {
                throw new com.example.social.domain.shared.DomainException("内容审核服务超时（模拟故障）");
            }
            for (String word : BLOCK_WORDS) {
                if (content.contains(word)) {
                    log.info("内容审核拒绝 authorId={} 命中={}", authorId, word);
                    return new ModerationResult(false, "敏感词", "包含违禁词: " + word);
                }
            }
            return new ModerationResult(true, "正常", "通过");
        });
    }
}
