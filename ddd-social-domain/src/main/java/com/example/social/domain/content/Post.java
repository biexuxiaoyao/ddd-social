package com.example.social.domain.content;

import com.example.social.domain.shared.AggregateRoot;
import com.example.social.domain.shared.DomainException;
import com.example.social.domain.content.event.PostPublishedEvent;
import com.example.social.domain.content.event.PostRemovedEvent;
import lombok.Getter;

import java.time.Instant;
import java.util.Objects;

/**
 * 动态聚合根。
 *
 * DDD 要点：
 * 1. 状态机：DRAFT → PUBLISHED → REMOVED（单向，下架不可恢复——合规要求）；
 * 2. 内容不变量：长度 1~5000；
 * 3. 【高频计数不进聚合】：点赞数/评论数是投影（独立计数存储，最终一致），
 *    避免高频点赞冲击聚合版本——这是社交系统与电商订单的关键建模差异（见建模决策表）；
 * 4. 编辑守卫：仅已发布状态可编辑，且记录编辑时间。
 */
@Getter
public class Post extends AggregateRoot<String> {

    /** 内容长度上限 */
    public static final int MAX_CONTENT_LENGTH = 5000;

    private final String postId;
    private final String authorId;
    private String content;
    private Visibility visibility;
    private PostStatus status;
    private Instant publishedAt;
    private Instant editedAt;
    private String removedReason;

    Post(String postId, String authorId, String content, Visibility visibility) {
        Objects.requireNonNull(postId, "动态ID不能为空");
        Objects.requireNonNull(authorId, "作者不能为空");
        assertContentValid(content);
        this.postId = postId;
        this.authorId = authorId;
        this.content = content;
        this.visibility = visibility;
        this.status = PostStatus.DRAFT;
    }

    /** 仅供基础设施层重建聚合使用。 */
    public static Post reconstitute(String postId, String authorId, String content, Visibility visibility,
                                    PostStatus status, Instant publishedAt, Instant editedAt, String removedReason) {
        Post post = new Post(postId, authorId, content, visibility);
        post.status = status;
        post.publishedAt = publishedAt;
        post.editedAt = editedAt;
        post.removedReason = removedReason;
        return post;
    }

    public void publish(Instant at) {
        if (status != PostStatus.DRAFT) {
            throw new DomainException("只有草稿可以发布");
        }
        this.status = PostStatus.PUBLISHED;
        this.publishedAt = at;
        registerEvent(new PostPublishedEvent(postId, authorId, visibility, content.length(), at));
    }

    public void editContent(String newContent, Instant at) {
        if (status != PostStatus.PUBLISHED) {
            throw new DomainException("只有已发布的动态可以编辑");
        }
        assertContentValid(newContent);
        this.content = newContent;
        this.editedAt = at;
    }

    /** 下架（违规/作者删除）：单向不可恢复。 */
    public void remove(String reason) {
        if (status == PostStatus.REMOVED) {
            throw new DomainException("动态已下架，不可重复操作");
        }
        this.status = PostStatus.REMOVED;
        this.removedReason = reason;
        registerEvent(new PostRemovedEvent(postId, authorId, reason));
    }

    private void assertContentValid(String content) {
        if (content == null || content.isBlank()) {
            throw new DomainException("动态内容不能为空");
        }
        if (content.length() > MAX_CONTENT_LENGTH) {
            throw new DomainException("动态内容超过" + MAX_CONTENT_LENGTH + "字上限");
        }
    }

    @Override
    public String getId() {
        return postId;
    }
}
