package com.example.social.infrastructure.repository;

import com.example.social.domain.content.Comment;
import com.example.social.domain.content.CommentRepository;
import com.example.social.infrastructure.persistence.converter.CommentConverter;
import com.example.social.infrastructure.persistence.jpa.CommentJpaRepository;
import com.example.social.infrastructure.persistence.po.CommentPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CommentRepositoryImpl implements CommentRepository {

    private final CommentJpaRepository jpa;

    @Override
    public void save(Comment comment) {
        jpa.save(CommentConverter.toPO(comment));
    }

    @Override
    public Optional<Comment> find(String commentId) {
        return jpa.findById(commentId).map(CommentConverter::toAggregate);
    }

    @Override
    public List<Comment> findRootsByPost(String postId, int limit) {
        return jpa.findTop20ByPostIdAndRootCommentIdIsNullOrderByCreatedAtDesc(postId).stream()
                .limit(limit).map(CommentConverter::toAggregate).toList();
    }

    @Override
    public List<Comment> findRepliesByRoot(String rootCommentId, int limit) {
        return jpa.findTop20ByRootCommentIdOrderByCreatedAtAsc(rootCommentId).stream()
                .limit(limit).map(CommentConverter::toAggregate).toList();
    }

    @Override
    public long countByPost(String postId) {
        return jpa.countByPostId(postId);
    }
}
