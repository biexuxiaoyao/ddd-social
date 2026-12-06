package com.example.social.application.feed;

import com.example.social.domain.shared.DomainException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Feed 游标编解码：
 * 游标 = (score, postId) 的 Base64 串 —— 对客户端不透明、防伪造翻页。
 * 为什么不用 offset：Feed 是持续插入的数据流，offset 分页会重复/跳条；
 * 游标（最后一条的 score）天然幂等——大 V 粉丝列表同理。
 */
public final class CursorCodec {

    private CursorCodec() {
    }

    public static String encode(long score, String postId) {
        String raw = score + "|" + postId;
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    public record Cursor(long score, String postId) {
    }

    public static Cursor decode(String cursor) {
        if (cursor == null || cursor.isBlank()) {
            return null;
        }
        try {
            String raw = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8);
            String[] parts = raw.split("\\|", 2);
            return new Cursor(Long.parseLong(parts[0]), parts[1]);
        } catch (Exception e) {
            throw new DomainException("游标非法或已过期，请从头翻页");
        }
    }
}
