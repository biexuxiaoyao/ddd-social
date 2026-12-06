package com.example.social.infrastructure.persistence.po;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** 收件箱投影 PO：score=发布时间毫秒（游标分页排序键）。 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "t_inbox")
public class InboxPO {

    @Id
    @Column(name = "inbox_key", length = 80)
    private String inboxKey;

    @Column(name = "owner_user_id", length = 32)
    private String ownerUserId;

    @Column(name = "post_id", length = 32)
    private String postId;

    @Column(name = "author_id", length = 32)
    private String authorId;

    private long score;

    @Column(name = "created_at")
    private Instant createdAt;
}
