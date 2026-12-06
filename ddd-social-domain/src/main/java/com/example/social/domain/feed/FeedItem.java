package com.example.social.domain.feed;

import java.time.Instant;

/** 时间线条目（读模型）。 */
public record FeedItem(String postId, String authorId, long score, Instant publishedAt) {
}
