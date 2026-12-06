package com.example.social.infrastructure.persistence.po;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** 点赞记录 PO：like_key = "userId:postId"（幂等唯一键）。 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "t_like")
public class LikePO {

    @Id
    @Column(name = "like_key", length = 80)
    private String likeKey;

    @Column(name = "user_id", length = 32)
    private String userId;

    @Column(name = "post_id", length = 32)
    private String postId;

    @Column(name = "created_at")
    private Instant createdAt;
}
