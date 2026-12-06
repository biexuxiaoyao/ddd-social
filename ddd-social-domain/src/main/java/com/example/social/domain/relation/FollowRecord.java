package com.example.social.domain.relation;

import com.example.social.domain.shared.Entity;

import java.time.Instant;
import java.util.Objects;

/**
 * 关注关系记录（简单实体）——【建模决策表】示范：
 * 关注/取关是高频、规则稀疏的操作（不能重复、不能关注自己由服务守卫即可），
 * 聚合化的收益低于成本。关系方向的语义由查询侧表达（关注列表/粉丝列表）。
 */
public class FollowRecord extends Entity<String> {

    private final String followerId;   // 关注者
    private final String followeeId;   // 被关注者
    private final Instant createdAt;

    FollowRecord(String followerId, String followeeId, Instant createdAt) {
        Objects.requireNonNull(followerId, "关注者不能为空");
        Objects.requireNonNull(followeeId, "被关注者不能为空");
        this.followerId = followerId;
        this.followeeId = followeeId;
        this.createdAt = createdAt;
    }

    public static FollowRecord create(String followerId, String followeeId, Instant at) {
        return new FollowRecord(followerId, followeeId, at);
    }

    /** 仅供基础设施层重建使用。 */
    public static FollowRecord reconstitute(String followerId, String followeeId, Instant createdAt) {
        return new FollowRecord(followerId, followeeId, createdAt);
    }

    @Override
    public String getId() {
        return followerId + ":" + followeeId;
    }

    public String getFollowerId() { return followerId; }
    public String getFolloweeId() { return followeeId; }
    public Instant getCreatedAt() { return createdAt; }
}
