package com.example.social.infrastructure.persistence.converter;

import com.example.social.domain.content.Post;
import com.example.social.infrastructure.persistence.po.PostPO;

/** 动态聚合 ↔ PO（纯标量）。 */
public final class PostConverter {

    private PostConverter() {
    }

    public static PostPO toPO(Post post) {
        PostPO po = new PostPO();
        po.setPostId(post.getId());
        copyScalars(post, po);
        return po;
    }

    public static void copy(Post source, PostPO target) {
        copyScalars(source, target);
    }

    public static Post toAggregate(PostPO po) {
        return Post.reconstitute(po.getPostId(), po.getAuthorId(), po.getContent(), po.getVisibility(),
                po.getStatus(), po.getPublishedAt(), po.getEditedAt(), po.getRemovedReason());
    }

    private static void copyScalars(Post post, PostPO po) {
        po.setAuthorId(post.getAuthorId());
        po.setContent(post.getContent());
        po.setVisibility(post.getVisibility());
        po.setStatus(post.getStatus());
        po.setPublishedAt(post.getPublishedAt());
        po.setEditedAt(post.getEditedAt());
        po.setRemovedReason(post.getRemovedReason());
    }
}
