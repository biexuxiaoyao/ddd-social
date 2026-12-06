package com.example.social.application.feed.dto;

import com.example.social.domain.feed.FeedPage;
import com.example.social.application.feed.CursorCodec;

import java.util.List;

/** 时间线页查询结果。 */
public record FeedPageDTO(List<FeedItemDTO> items, String nextCursor, boolean hasNext, String mode) {

    public static FeedPageDTO from(FeedPage page) {
        return new FeedPageDTO(
                page.items().stream().map(FeedItemDTO::from).toList(),
                page.hasNext() ? CursorCodec.encode(page.nextCursorScore(), page.nextCursorPostId()) : null,
                page.hasNext(),
                page.mode().name());
    }
}
