package com.example.social.infrastructure.repository;

import com.example.social.domain.content.Post;
import com.example.social.domain.content.PostRepository;
import com.example.social.infrastructure.persistence.converter.PostConverter;
import com.example.social.infrastructure.persistence.jpa.PostJpaRepository;
import com.example.social.infrastructure.persistence.po.PostPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PostRepositoryImpl implements PostRepository {

    private final PostJpaRepository jpa;

    @Override
    public void save(Post post) {
        PostPO po = jpa.findById(post.getId()).orElse(null);
        if (po == null) {
            jpa.save(PostConverter.toPO(post));
        } else {
            PostConverter.copy(post, po);
            jpa.save(po);
        }
    }

    @Override
    public Optional<Post> find(String postId) {
        return jpa.findById(postId).map(PostConverter::toAggregate);
    }

    @Override
    public List<Post> findRecentByAuthor(String authorId, int limit) {
        return jpa.findTop50ByAuthorIdOrderByPublishedAtDesc(authorId).stream()
                .limit(limit).map(PostConverter::toAggregate).toList();
    }

    @Override
    public List<Post> findByAuthorBefore(String authorId, Instant before, int limit) {
        return jpa.findTop50ByAuthorIdAndPublishedAtBeforeOrderByPublishedAtDesc(authorId, before).stream()
                .limit(limit).map(PostConverter::toAggregate).toList();
    }
}
