package com.example.social.domain.content;

/**
 * 内容审核端口（防腐层）——发布前机审。
 * 真实实现对接内容安全服务（如阿里绿网/腾讯天御）；适配器内嵌限流+熔断
 * （内容安全服务按量计费且可能抖动——熔断后降级为"先发后审"队列，见 README）。
 */
public interface ContentModerationPort {

    ModerationResult review(String authorId, String content);

    record ModerationResult(boolean approved, String label, String reason) {
    }
}
