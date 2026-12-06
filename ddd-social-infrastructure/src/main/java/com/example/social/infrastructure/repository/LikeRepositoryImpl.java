package com.example.social.infrastructure.repository;

import com.example.social.domain.interaction.LikeRecord;
import com.example.social.domain.interaction.LikeRepository;
import com.example.social.infrastructure.persistence.jpa.LikeJpaRepository;
import com.example.social.infrastructure.persistence.po.LikePO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class LikeRepositoryImpl implements LikeRepository {

    private final LikeJpaRepository jpa;

    @Override
    public void save(LikeRecord record) {
        LikePO po = jpa.findById(record.getId()).orElseGet(LikePO::new);
        po.setLikeKey(record.getId());
        po.setUserId(record.getUserId());
        po.setPostId(record.getPostId());
        po.setCreatedAt(record.getCreatedAt());
        jpa.save(po);
    }

    @Override
    public void delete(String userId, String postId) {
        jpa.findById(userId + ":" + postId).ifPresent(jpa::delete);
    }

    @Override
    public Optional<LikeRecord> find(String userId, String postId) {
        return jpa.findByUserIdAndPostId(userId, postId)
                .map(po -> LikeRecord.reconstitute(po.getUserId(), po.getPostId(), po.getCreatedAt()));
    }

    @Override
    public long countByPost(String postId) {
        return jpa.countByPostId(postId);
    }
}
