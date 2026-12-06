package com.example.social.domain.feed;

import com.example.social.domain.shared.Entity;

import java.time.Instant;
import java.util.Objects;

/**
 * 收件箱条目——Feed 的【投影】（Projection）而非聚合：
 * 它是"动态发布事件"在粉丝侧的物化视图，由扩散过程写入，没有业务行为。
 * （建模决策表：投影不是聚合——聚合承载业务规则，投影承载查询性能。）
 *
 * score = 发布时间毫秒值：游标分页的排序键（见 CursorCodec）。
 */
public class InboxItem extends Entity<String> {

    private final String ownerUserId;
    private final String postId;
    private final String authorId;
    private final long score;
    private final Instant createdAt;

    InboxItem(String ownerUserId, String postId, String authorId, long score, Instant createdAt) {
        Objects.requireNonNull(ownerUserId, "收件箱归属者不能为空");
        this.ownerUserId = ownerUserId;
        this.postId = postId;
        this.authorId = authorId;
        this.score = score;
        this.createdAt = createdAt;
    }

    public static InboxItem create(String ownerUserId, String postId, String authorId, long score, Instant at) {
        return new InboxItem(ownerUserId, postId, authorId, score, at);
    }

    /** 仅供基础设施层重建使用。 */
    public static InboxItem reconstitute(String ownerUserId, String postId, String authorId,
                                         long score, Instant createdAt) {
        return new InboxItem(ownerUserId, postId, authorId, score, createdAt);
    }

    @Override
    public String getId() {
        return ownerUserId + ":" + postId;
    }

    public String getOwnerUserId() { return ownerUserId; }
    public String getPostId() { return postId; }
    public String getAuthorId() { return authorId; }
    public long getScore() { return score; }
    public Instant getCreatedAt() { return createdAt; }
}
