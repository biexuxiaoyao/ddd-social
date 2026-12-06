package com.example.social.domain.content;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

/** 动态工厂：生成动态ID。 */
public class PostFactory {

    private static final AtomicLong SEQ = new AtomicLong();

    public Post create(String authorId, String content, Visibility visibility) {
        return new Post("P" + SEQ.incrementAndGet(), authorId, content, visibility);
    }
}
