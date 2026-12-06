package com.example.social.domain.feed;

/**
 * Feed 分发模式。
 *
 * 推模式（写扩散）：发布时写入每个粉丝的收件箱 —— 读快、写放大；
 *   适合粉丝少的普通用户（写 N 次，N=粉丝数，很小）。
 * 拉模式（读扩散）：读时聚合作者的发件箱 —— 写轻、读放大；
 *   适合大V（百万粉丝推不动，读时按需拉取）。
 * 混合模式：普通人推、大V拉 —— 工业界主流（微博/Instagram 方案）。
 */
public enum FeedMode {

    PUSH("推模式"),
    PULL("拉模式"),
    HYBRID("混合模式");

    private final String description;

    FeedMode(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
