package com.example.social.domain.trending;

/**
 * 热度计分规则（纯函数领域规则）：
 * score = 点赞×3 + 评论×5 + 浏览×1
 * 权重体现业务判断：评论（深度互动）> 点赞（轻互动）> 浏览（弱信号）。
 * 时间衰减在榜单聚合层处理（ScoreBoard 重算时按发布小时衰减）。
 */
public final class HotScoreCalculator {

    private static final long LIKE_WEIGHT = 3;
    private static final long COMMENT_WEIGHT = 5;
    private static final long VIEW_WEIGHT = 1;

    private HotScoreCalculator() {
    }

    public static long score(long likes, long comments, long views) {
        return likes * LIKE_WEIGHT + comments * COMMENT_WEIGHT + views * VIEW_WEIGHT;
    }

    /** 点赞增量分。 */
    public static long likeDelta() {
        return LIKE_WEIGHT;
    }

    /** 评论增量分。 */
    public static long commentDelta() {
        return COMMENT_WEIGHT;
    }
}
