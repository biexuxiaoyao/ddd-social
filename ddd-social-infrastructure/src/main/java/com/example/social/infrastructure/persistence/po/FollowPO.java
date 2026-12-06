package com.example.social.infrastructure.persistence.po;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** 关注关系 PO。复合主键简化为 "followerId:followeeId"；follower_id 加索引供粉丝列表查询。 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "t_follow")
public class FollowPO {

    @Id
    @Column(name = "follow_key", length = 80)
    private String followKey;

    @Column(name = "follower_id", length = 32)
    private String followerId;

    @Column(name = "followee_id", length = 32)
    private String followeeId;

    @Column(name = "created_at")
    private Instant createdAt;
}
