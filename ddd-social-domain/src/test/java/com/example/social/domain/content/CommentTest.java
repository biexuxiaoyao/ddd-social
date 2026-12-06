package com.example.social.domain.content;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 评论聚合测试：两级结构守卫。 */
class CommentTest {

    @Test
    void 根评论与回复的判别() {
        Comment root = new Comment("C1", "P1", "U001", "沙发", null, null, Instant.now());
        Comment reply = new Comment("C2", "P1", "U002", "板凳", "C1", "U001", Instant.now());
        assertNull(root.getRootCommentId());
        assertFalse(root.isReply());
        assertEquals("C1", reply.getRootCommentId());
        assertTrue(reply.isReply());
    }

    @Test
    void 评论超长被拒绝() {
        String longContent = "c".repeat(501);
        assertThrows(com.example.social.domain.shared.DomainException.class,
                () -> new Comment("C3", "P1", "U001", longContent, null, null, Instant.now()));
    }
}
