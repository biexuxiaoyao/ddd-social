package com.example.social.domain.interaction;

import java.util.Optional;

public interface LikeRepository {

    void save(LikeRecord record);

    void delete(String userId, String postId);

    Optional<LikeRecord> find(String userId, String postId);

    /** 精确计数（对账用；高频读走计数投影缓存）。 */
    long countByPost(String postId);
}
