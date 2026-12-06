package com.example.social.infrastructure.persistence.jpa;

import com.example.social.infrastructure.persistence.po.PostPO;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostJpaRepository extends JpaRepository<PostPO, String> {

    List<PostPO> findTop50ByAuthorIdOrderByPublishedAtDesc(String authorId);

    List<PostPO> findTop50ByAuthorIdAndPublishedAtBeforeOrderByPublishedAtDesc(String authorId, java.time.Instant before);
}
