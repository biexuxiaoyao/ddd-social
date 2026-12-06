package com.example.social.domain.content;

/** 内容可见范围。 */
public enum Visibility {

    PUBLIC("公开"),
    FOLLOWERS_ONLY("仅粉丝可见");

    private final String description;

    Visibility(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
