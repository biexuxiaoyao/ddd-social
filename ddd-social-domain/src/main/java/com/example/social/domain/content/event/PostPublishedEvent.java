package com.example.social.domain.content.event;

import com.example.social.domain.content.Visibility;
import com.example.social.domain.shared.event.AbstractDomainEvent;
import lombok.Getter;

import java.time.Instant;

/** 动态已发布事件：Feed 上下文据此决定推/拉扩散；热度榜据此计分。 */
@Getter
public class PostPublishedEvent extends AbstractDomainEvent {

    private final String postId;
    private final String authorId;
    private final Visibility visibility;
    private final int contentLength;
    private final Instant publishedAt;

    public PostPublishedEvent(String postId, String authorId, Visibility visibility,
                              int contentLength, Instant publishedAt) {
        this.postId = postId;
        this.authorId = authorId;
        this.visibility = visibility;
        this.contentLength = contentLength;
        this.publishedAt = publishedAt;
    }
}
