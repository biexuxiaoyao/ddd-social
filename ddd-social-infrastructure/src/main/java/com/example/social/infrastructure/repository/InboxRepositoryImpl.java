package com.example.social.infrastructure.repository;

import com.example.social.domain.feed.InboxItem;
import com.example.social.domain.feed.InboxRepository;
import com.example.social.infrastructure.persistence.converter.InboxConverter;
import com.example.social.infrastructure.persistence.jpa.InboxJpaRepository;
import com.example.social.infrastructure.persistence.po.InboxPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class InboxRepositoryImpl implements InboxRepository {

    private final InboxJpaRepository jpa;

    @Override
    public void save(InboxItem item) {
        InboxPO po = jpa.findById(item.getId()).orElseGet(InboxPO::new);
        po.setInboxKey(item.getId());
        po.setOwnerUserId(item.getOwnerUserId());
        po.setPostId(item.getPostId());
        po.setAuthorId(item.getAuthorId());
        po.setScore(item.getScore());
        po.setCreatedAt(item.getCreatedAt());
        jpa.save(po);
    }

    @Override
    public void deleteByOwnerAndPost(String ownerUserId, String postId) {
        jpa.findById(ownerUserId + ":" + postId).ifPresent(jpa::delete);
    }

    @Override
    public List<InboxItem> pageByOwner(String ownerUserId, Long beforeScore, int limit) {
        List<InboxPO> list = beforeScore == null
                ? jpa.findTop20ByOwnerUserIdOrderByScoreDesc(ownerUserId)
                : jpa.findTop20ByOwnerUserIdAndScoreLessThanOrderByScoreDesc(ownerUserId, beforeScore);
        return list.stream().limit(limit).map(InboxConverter::toDomain).toList();
    }

    @Override
    public long countByOwner(String ownerUserId) {
        return jpa.countByOwnerUserId(ownerUserId);
    }
}
