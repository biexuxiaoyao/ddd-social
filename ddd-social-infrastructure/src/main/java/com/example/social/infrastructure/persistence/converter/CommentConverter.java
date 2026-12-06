package com.example.social.infrastructure.persistence.converter;

import com.example.social.domain.content.Comment;
import com.example.social.infrastructure.persistence.po.CommentPO;

/** 评论聚合 ↔ PO。 */
public final class CommentConverter {

    private CommentConverter() {
    }

    public static CommentPO toPO(Comment comment) {
        CommentPO po = new CommentPO();
        po.setCommentId(comment.getId());
        po.setPostId(comment.getPostId());
        po.setAuthorId(comment.getAuthorId());
        po.setContent(comment.getContent());
        po.setRootCommentId(comment.getRootCommentId());
        po.setReplyToUserId(comment.getReplyToUserId());
        po.setCreatedAt(comment.getCreatedAt());
        po.setRemoved(comment.isRemoved());
        return po;
    }

    public static Comment toAggregate(CommentPO po) {
        return Comment.reconstitute(po.getCommentId(), po.getPostId(), po.getAuthorId(), po.getContent(),
                po.getRootCommentId(), po.getReplyToUserId(), po.getCreatedAt(), po.isRemoved());
    }
}
