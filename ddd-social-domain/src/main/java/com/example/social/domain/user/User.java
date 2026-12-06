package com.example.social.domain.user;

import com.example.social.domain.shared.DomainException;

/**
 * 用户——【事务脚本】示范（建模决策表）：
 * 资料类数据"字段多、规则少"，贫血实体即可；
 * 社交系统真正复杂的是关系与内容分发，不在资料上堆领域逻辑。
 */
public class User {

    private String userId;
    private String nickname;
    private String avatar;
    private String bio;

    public User(String userId, String nickname, String avatar, String bio) {
        if (userId == null || userId.isBlank()) {
            throw new DomainException("用户ID不能为空");
        }
        this.userId = userId;
        this.nickname = nickname;
        this.avatar = avatar;
        this.bio = bio;
    }

    public void changeProfile(String nickname, String avatar, String bio) {
        if (nickname == null || nickname.isBlank()) {
            throw new DomainException("昵称不能为空");
        }
        this.nickname = nickname;
        this.avatar = avatar;
        this.bio = bio;
    }

    public String getUserId() { return userId; }
    public String getNickname() { return nickname; }
    public String getAvatar() { return avatar; }
    public String getBio() { return bio; }
}
