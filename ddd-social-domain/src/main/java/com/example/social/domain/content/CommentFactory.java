package com.example.social.domain.content;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

/** 评论工厂。 */
public class CommentFactory {

    private static final AtomicLong SEQ = new AtomicLong();

    public Comment createRoot(String postId, String authorId, String content) {
        return new Comment("C" + SEQ.incrementAndGet(), postId, authorId, content, null, null, Instant.now());
    }

    public Comment createReply(String postId, String authorId, String content,
                               String rootCommentId, String replyToUserId) {
        return new Comment("C" + SEQ.incrementAndGet(), postId, authorId, content, rootCommentId, replyToUserId, Instant.now());
    }
}
