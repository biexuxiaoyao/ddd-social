package com.example.social.domain.content;

/** 动态状态机：草稿 → 已发布 → 已下架（违规删除）。 */
public enum PostStatus {

    DRAFT("草稿"),
    PUBLISHED("已发布"),
    REMOVED("已下架");

    private final String description;

    PostStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
