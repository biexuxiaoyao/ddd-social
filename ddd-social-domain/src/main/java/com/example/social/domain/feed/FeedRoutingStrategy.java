package com.example.social.domain.feed;

/**
 * Feed 路由策略：按作者的粉丝规模决定其内容的分发模式。
 *
 * 策略模式的社交版应用——阈值可配置（如生产环境 10 万粉丝），
 * 本演示项目阈值调小（默认 3）便于观察两种模式的差异。
 */
public class FeedRoutingStrategy {

    private final int pushFollowerThreshold;

    public FeedRoutingStrategy(int pushFollowerThreshold) {
        this.pushFollowerThreshold = pushFollowerThreshold;
    }

    /**
     * 决策：作者粉丝数 < 阈值 → 推模式（写扩散给粉丝收件箱）；
     *       否则 → 拉模式（大V内容不做写扩散，读时聚合）。
     */
    public FeedMode decide(String authorId, int followerCount) {
        return followerCount < pushFollowerThreshold ? FeedMode.PUSH : FeedMode.PULL;
    }

    public int getPushFollowerThreshold() {
        return pushFollowerThreshold;
    }
}
