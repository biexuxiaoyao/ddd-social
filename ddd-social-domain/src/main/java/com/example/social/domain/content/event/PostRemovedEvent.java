package com.example.social.domain.content.event;

import com.example.social.domain.shared.event.AbstractDomainEvent;
import lombok.Getter;

/** 动态已下架事件：Feed 收件箱清理、计数对账的触发点。 */
@Getter
public class PostRemovedEvent extends AbstractDomainEvent {

    private final String postId;
    private final String authorId;
    private final String reason;

    public PostRemovedEvent(String postId, String authorId, String reason) {
        this.postId = postId;
        this.authorId = authorId;
        this.reason = reason;
    }
}
