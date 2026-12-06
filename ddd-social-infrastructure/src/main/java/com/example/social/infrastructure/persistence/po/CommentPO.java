package com.example.social.infrastructure.persistence.po;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "t_comment")
public class CommentPO {

    @Id
    @Column(name = "comment_id", length = 32)
    private String commentId;

    @Column(name = "post_id", length = 32)
    private String postId;

    @Column(name = "author_id", length = 32)
    private String authorId;

    @Column(length = 500)
    private String content;

    @Column(name = "root_comment_id", length = 32)
    private String rootCommentId;

    @Column(name = "reply_to_user_id", length = 32)
    private String replyToUserId;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "removed")
    private boolean removed;
}
