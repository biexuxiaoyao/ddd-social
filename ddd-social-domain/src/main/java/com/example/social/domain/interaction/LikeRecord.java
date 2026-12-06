package com.example.social.domain.interaction;

import com.example.social.domain.shared.Entity;

import java.time.Instant;
import java.util.Objects;

/** 点赞记录（简单实体）：幂等键=(用户, 动态)；计数本身是投影（见建模决策表）。 */
public class LikeRecord extends Entity<String> {

    private final String userId;
    private final String postId;
    private final Instant createdAt;

    LikeRecord(String userId, String postId, Instant createdAt) {
        Objects.requireNonNull(userId, "用户不能为空");
        Objects.requireNonNull(postId, "动态不能为空");
        this.userId = userId;
        this.postId = postId;
        this.createdAt = createdAt;
    }

    public static LikeRecord create(String userId, String postId, Instant at) {
        return new LikeRecord(userId, postId, at);
    }

    /** 仅供基础设施层重建使用。 */
    public static LikeRecord reconstitute(String userId, String postId, Instant createdAt) {
        return new LikeRecord(userId, postId, createdAt);
    }

    @Override
    public String getId() {
        return userId + ":" + postId;
    }

    public String getUserId() { return userId; }
    public String getPostId() { return postId; }
    public Instant getCreatedAt() { return createdAt; }
}
