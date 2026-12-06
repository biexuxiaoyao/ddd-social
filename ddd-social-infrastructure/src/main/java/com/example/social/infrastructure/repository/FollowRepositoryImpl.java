package com.example.social.infrastructure.repository;

import com.example.social.domain.relation.FollowRecord;
import com.example.social.domain.relation.FollowRepository;
import com.example.social.infrastructure.persistence.jpa.FollowJpaRepository;
import com.example.social.infrastructure.persistence.po.FollowPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class FollowRepositoryImpl implements FollowRepository {

    private final FollowJpaRepository jpa;

    @Override
    public void save(FollowRecord record) {
        FollowPO po = jpa.findById(record.getId()).orElseGet(FollowPO::new);
        po.setFollowKey(record.getId());
        po.setFollowerId(record.getFollowerId());
        po.setFolloweeId(record.getFolloweeId());
        po.setCreatedAt(record.getCreatedAt());
        jpa.save(po);
    }

    @Override
    public void delete(FollowRecord record) {
        jpa.findById(record.getId()).ifPresent(jpa::delete);
    }

    @Override
    public Optional<FollowRecord> find(String followerId, String followeeId) {
        return jpa.findByFollowerIdAndFolloweeId(followerId, followeeId).map(this::toDomain);
    }

    @Override
    public List<FollowRecord> findByFollower(String followerId) {
        return jpa.findByFollowerId(followerId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<FollowRecord> findByFollowee(String followeeId) {
        return jpa.findByFolloweeId(followeeId).stream().map(this::toDomain).toList();
    }

    @Override
    public long countByFollower(String followerId) {
        return jpa.countByFollowerId(followerId);
    }

    @Override
    public long countByFollowee(String followeeId) {
        return jpa.countByFolloweeId(followeeId);
    }

    private FollowRecord toDomain(FollowPO po) {
        return FollowRecord.reconstitute(po.getFollowerId(), po.getFolloweeId(), po.getCreatedAt());
    }
}
