package com.example.social.application.feed.dto;

import com.example.social.domain.feed.FeedItem;
import com.example.social.application.feed.CursorCodec;

import java.time.Instant;

/** 时间线条目查询结果。 */
public record FeedItemDTO(String postId, String authorId, Instant publishedAt, String cursor) {

    public static FeedItemDTO from(FeedItem item) {
        return new FeedItemDTO(item.postId(), item.authorId(), item.publishedAt(),
                CursorCodec.encode(item.score(), item.postId()));
    }
}
