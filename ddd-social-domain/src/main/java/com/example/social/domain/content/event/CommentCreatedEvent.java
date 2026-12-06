package com.example.social.domain.content.event;

import com.example.social.domain.shared.event.AbstractDomainEvent;
import lombok.Getter;

import java.time.Instant;

/** 评论已创建事件：计数投影与热度计分。 */
@Getter
public class CommentCreatedEvent extends AbstractDomainEvent {

    private final String commentId;
    private final String postId;
    private final String authorId;
    private final Instant createdAt;

    public CommentCreatedEvent(String commentId, String postId, String authorId, Instant createdAt) {
        this.commentId = commentId;
        this.postId = postId;
        this.authorId = authorId;
        this.createdAt = createdAt;
    }
}
