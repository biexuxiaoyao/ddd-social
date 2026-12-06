package com.example.social.domain.content;

import com.example.social.domain.content.event.PostPublishedEvent;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** 动态聚合测试：状态机、内容不变量。 */
class PostTest {

    @Test
    void 草稿发布后状态流转并发布事件() {
        Post post = new Post("P1", "U001", "hello world", Visibility.PUBLIC);
        post.publish(Instant.now());
        assertEquals(PostStatus.PUBLISHED, post.getStatus());
        assertEquals(1, post.pullDomainEvents().size());
    }

    @Test
    void 已发布后不可再次发布() {
        Post post = new Post("P1", "U001", "hello", Visibility.PUBLIC);
        post.publish(Instant.now());
        assertThrows(com.example.social.domain.shared.DomainException.class, () -> post.publish(Instant.now()));
    }

    @Test
    void 内容超长被拒绝() {
        String longContent = "a".repeat(5001);
        assertThrows(com.example.social.domain.shared.DomainException.class,
                () -> new Post("P1", "U001", longContent, Visibility.PUBLIC));
    }

    @Test
    void 空内容被拒绝() {
        assertThrows(com.example.social.domain.shared.DomainException.class,
                () -> new Post("P1", "U001", "  ", Visibility.PUBLIC));
    }

    @Test
    void 下架后不可编辑与重复下架() {
        Post post = new Post("P1", "U001", "hello", Visibility.PUBLIC);
        post.publish(Instant.now());
        post.remove("违规");
        assertThrows(com.example.social.domain.shared.DomainException.class,
                () -> post.editContent("new", Instant.now()));
        assertThrows(com.example.social.domain.shared.DomainException.class, () -> post.remove("again"));
    }
}
