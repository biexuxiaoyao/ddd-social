package com.example.social.domain.content;

import java.util.List;
import java.util.Optional;

public interface CommentRepository {

    void save(Comment comment);

    Optional<Comment> find(String commentId);

    /** 动态的根评论（分页取前 N）。 */
    List<Comment> findRootsByPost(String postId, int limit);

    /** 根评论下的回复。 */
    List<Comment> findRepliesByRoot(String rootCommentId, int limit);

    long countByPost(String postId);
}
