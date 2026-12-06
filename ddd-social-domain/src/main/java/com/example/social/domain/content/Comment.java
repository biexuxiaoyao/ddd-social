package com.example.social.domain.content;

import com.example.social.domain.shared.AggregateRoot;
import com.example.social.domain.shared.DomainException;
import com.example.social.domain.content.event.CommentCreatedEvent;
import lombok.Getter;

import java.time.Instant;
import java.util.Objects;

/**
 * 评论聚合根（两级结构：根评论 / 回复）。
 * 不变量：内容 1~500 字；回复必须归属同一动态（rootId 为空=根评论）。
 */
@Getter
public class Comment extends AggregateRoot<String> {

    public static final int MAX_LENGTH = 500;

    private final String commentId;
    private final String postId;
    private final String authorId;
    private String content;
    /** 根评论ID：null=根评论；非空=对根评论的回复 */
    private final String rootCommentId;
    /** 被回复人（仅回复场景，用于"回复@某人"展示） */
    private final String replyToUserId;
    private final Instant createdAt;
    private boolean removed;

    Comment(String commentId, String postId, String authorId, String content,
            String rootCommentId, String replyToUserId, Instant createdAt) {
        Objects.requireNonNull(commentId, "评论ID不能为空");
        Objects.requireNonNull(postId, "动态ID不能为空");
        assertContentValid(content);
        this.commentId = commentId;
        this.postId = postId;
        this.authorId = authorId;
        this.content = content;
        this.rootCommentId = rootCommentId;
        this.replyToUserId = replyToUserId;
        this.createdAt = createdAt;
    }

    /** 仅供基础设施层重建聚合使用。 */
    public static Comment reconstitute(String commentId, String postId, String authorId, String content,
                                       String rootCommentId, String replyToUserId, Instant createdAt, boolean removed) {
        Comment comment = new Comment(commentId, postId, authorId, content, rootCommentId, replyToUserId, createdAt);
        comment.removed = removed;
        return comment;
    }

    public boolean isReply() {
        return rootCommentId != null;
    }

    public void remove() {
        this.removed = true;
    }

    private void assertContentValid(String content) {
        if (content == null || content.isBlank()) {
            throw new DomainException("评论内容不能为空");
        }
        if (content.length() > MAX_LENGTH) {
            throw new DomainException("评论不能超过" + MAX_LENGTH + "字");
        }
    }

    public CommentCreatedEvent toCreatedEvent() {
        return new CommentCreatedEvent(commentId, postId, authorId, createdAt);
    }

    @Override
    public String getId() {
        return commentId;
    }
}
