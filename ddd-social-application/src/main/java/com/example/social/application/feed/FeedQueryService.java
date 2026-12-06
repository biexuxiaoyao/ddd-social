package com.example.social.application.feed;

import com.example.social.application.feed.dto.FeedItemDTO;
import com.example.social.application.feed.dto.FeedPageDTO;
import com.example.social.domain.feed.FeedPage;
import com.example.social.domain.feed.TimelineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 时间线查询服务（CQRS 查询侧）：游标解码 → 领域归并 → 游标编码。 */
@Service
@RequiredArgsConstructor
public class FeedQueryService {

    private final TimelineService timelineService;

    @Transactional(readOnly = true)
    public FeedPageDTO timeline(String userId, String cursor, int limit) {
        var decoded = CursorCodec.decode(cursor);
        Long beforeScore = decoded == null ? null : decoded.score();
        FeedPage page = timelineService.timeline(userId, beforeScore, limit);
        return FeedPageDTO.from(page);
    }
}
