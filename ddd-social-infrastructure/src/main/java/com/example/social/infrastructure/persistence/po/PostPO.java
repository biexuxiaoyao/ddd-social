package com.example.social.infrastructure.persistence.po;

import com.example.social.domain.content.PostStatus;
import com.example.social.domain.content.Visibility;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "t_post")
public class PostPO {

    @Id
    @Column(name = "post_id", length = 32)
    private String postId;

    @Column(name = "author_id", length = 32)
    private String authorId;

    @Column(length = 5000)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private Visibility visibility;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private PostStatus status;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "edited_at")
    private Instant editedAt;

    @Column(name = "removed_reason", length = 255)
    private String removedReason;
}
