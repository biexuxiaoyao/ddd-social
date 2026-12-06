package com.example.social.domain.feed;

import java.util.List;

/** 时间线页：条目 + 下一页游标（null 表示没有更多）。游标编码由应用层完成。 */
public record FeedPage(List<FeedItem> items, Long nextCursorScore, String nextCursorPostId, FeedMode mode) {

    public boolean hasNext() {
        return nextCursorScore != null;
    }
}
