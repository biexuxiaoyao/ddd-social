package com.example.social.infrastructure.config;

import com.example.social.application.concurrence.ScoreBoard;
import com.example.social.domain.content.CommentFactory;
import com.example.social.domain.content.ContentModerationPort;
import com.example.social.domain.content.PostFactory;
import com.example.social.domain.content.Post;
import com.example.social.domain.content.PostRepository;
import com.example.social.domain.feed.FeedRoutingStrategy;
import com.example.social.domain.feed.InboxRepository;
import com.example.social.domain.feed.RelationReader;
import com.example.social.domain.feed.TimelineService;
import com.example.social.domain.relation.FollowRecord;
import com.example.social.domain.relation.FollowRepository;
import com.example.social.domain.feed.FeedItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/** 领域对象装配：领域类保持纯净（无 Spring 注解），由基础设施配置装配。 */
@Configuration
public class DomainModelConfiguration {

    @Bean
    public PostFactory postFactory() {
        return new PostFactory();
    }

    @Bean
    public CommentFactory commentFactory() {
        return new CommentFactory();
    }

    @Bean
    public FeedRoutingStrategy feedRoutingStrategy(
            @Value("${social.feed.push-threshold:3}") int pushThreshold) {
        return new FeedRoutingStrategy(pushThreshold);
    }

    @Bean
    public ScoreBoard trendingBoard() {
        return new ScoreBoard();
    }

    /** RelationReader 适配器：Feed 上下文的端口 → 关系上下文的仓储（防腐）。 */
    @Bean
    public RelationReader relationReader(FollowRepository followRepository) {
        return new RelationReader() {
            @Override
            public List<String> followeesOf(String userId) {
                return followRepository.findByFollower(userId).stream()
                        .map(FollowRecord::getFolloweeId).toList();
            }

            @Override
            public List<String> followersOf(String authorId) {
                return followRepository.findByFollowee(authorId).stream()
                        .map(FollowRecord::getFollowerId).toList();
            }

            @Override
            public int followerCountOf(String authorId) {
                return (int) followRepository.countByFollowee(authorId);
            }
        };
    }

    /** TimelineService：推（收件箱投影）+ 拉（作者发件箱）两路归并。 */
    @Bean
    public TimelineService timelineService(RelationReader relationReader, InboxRepository inboxRepository,
                                           PostRepository postRepository, FeedRoutingStrategy routingStrategy) {
        return new TimelineService(relationReader, inboxRepository,
                (authorId, beforeScore, limit) -> {
                    List<Post> posts = beforeScore == null
                            ? postRepository.findRecentByAuthor(authorId, limit)
                            : postRepository.findByAuthorBefore(authorId,
                                    java.time.Instant.ofEpochMilli(beforeScore), limit);
                    return posts.stream()
                            .filter(p -> p.getPublishedAt() != null)
                            .map(p -> new FeedItem(p.getId(), p.getAuthorId(),
                                    p.getPublishedAt().toEpochMilli(), p.getPublishedAt()))
                            .toList();
                }, routingStrategy);
    }
}
