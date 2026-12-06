package com.example.social.domain.relation;

import java.util.List;
import java.util.Optional;

public interface FollowRepository {

    void save(FollowRecord record);

    void delete(FollowRecord record);

    Optional<FollowRecord> find(String followerId, String followeeId);

    /** 关注列表（我关注的人）。 */
    List<FollowRecord> findByFollower(String followerId);

    /** 粉丝列表（关注我的人）。 */
    List<FollowRecord> findByFollowee(String followeeId);

    long countByFollower(String followerId);

    long countByFollowee(String followeeId);
}
