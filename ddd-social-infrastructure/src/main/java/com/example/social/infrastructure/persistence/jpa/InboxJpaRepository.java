package com.example.social.infrastructure.persistence.jpa;

import com.example.social.infrastructure.persistence.po.InboxPO;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InboxJpaRepository extends JpaRepository<InboxPO, String> {

    /** 游标分页：score < before 降序取前 limit 条；before 为 null 时取最新（重载）。 */
    List<InboxPO> findTop20ByOwnerUserIdAndScoreLessThanOrderByScoreDesc(String ownerUserId, long score);

    List<InboxPO> findTop20ByOwnerUserIdOrderByScoreDesc(String ownerUserId);

    long countByOwnerUserId(String ownerUserId);
}
