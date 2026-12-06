package com.example.social.application.trending;

import com.example.social.application.concurrence.ScoreBoard;
import com.example.social.application.trending.dto.TrendingEntryDTO;
import com.example.social.domain.content.event.CommentCreatedEvent;
import com.example.social.domain.trending.HotScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 热榜应用服务：评论事件 → 热度计分；点赞计分在 InteractionApplicationService。
 * 榜单 = ScoreBoard TopN（内存）；生产 = Redis ZSET + 定时衰减重算（分布式锁保护）。
 */
@Service
@RequiredArgsConstructor
public class TrendingApplicationService {

    private final ScoreBoard trendingBoard;

    @EventListener
    public void onCommentCreated(CommentCreatedEvent event) {
        trendingBoard.addScore(event.getPostId(), HotScoreCalculator.commentDelta());
    }

    public List<TrendingEntryDTO> top(int n) {
        return trendingBoard.topN(n).stream()
                .map(e -> new TrendingEntryDTO(e.member(), e.score()))
                .toList();
    }
}
