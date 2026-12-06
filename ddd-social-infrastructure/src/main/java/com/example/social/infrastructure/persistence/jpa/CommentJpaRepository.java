package com.example.social.infrastructure.persistence.jpa;

import com.example.social.infrastructure.persistence.po.CommentPO;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentJpaRepository extends JpaRepository<CommentPO, String> {

    List<CommentPO> findTop20ByPostIdAndRootCommentIdIsNullOrderByCreatedAtDesc(String postId);

    List<CommentPO> findTop20ByRootCommentIdOrderByCreatedAtAsc(String rootCommentId);

    long countByPostId(String postId);
}
