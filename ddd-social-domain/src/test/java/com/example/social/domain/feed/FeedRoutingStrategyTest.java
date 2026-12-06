package com.example.social.domain.feed;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** 推拉路由策略测试（阈值=3）。 */
class FeedRoutingStrategyTest {

    private final FeedRoutingStrategy strategy = new FeedRoutingStrategy(3);

    @Test
    void 粉丝少于阈值走推模式() {
        assertEquals(FeedMode.PUSH, strategy.decide("U003", 0));
        assertEquals(FeedMode.PUSH, strategy.decide("U003", 2));
    }

    @Test
    void 粉丝达到阈值走拉模式() {
        assertEquals(FeedMode.PULL, strategy.decide("U002", 3));
        assertEquals(FeedMode.PULL, strategy.decide("U002", 100));
    }
}
