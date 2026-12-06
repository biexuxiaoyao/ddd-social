package com.example.social.infrastructure.persistence.jpa;

import com.example.social.infrastructure.persistence.po.LikePO;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LikeJpaRepository extends JpaRepository<LikePO, String> {

    Optional<LikePO> findByUserIdAndPostId(String userId, String postId);

    long countByPostId(String postId);
}
