package com.example.social.infrastructure.persistence.jpa;

import com.example.social.infrastructure.persistence.po.FollowPO;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FollowJpaRepository extends JpaRepository<FollowPO, String> {

    List<FollowPO> findByFollowerId(String followerId);

    List<FollowPO> findByFolloweeId(String followeeId);

    long countByFollowerId(String followerId);

    long countByFolloweeId(String followeeId);

    Optional<FollowPO> findByFollowerIdAndFolloweeId(String followerId, String followeeId);
}
