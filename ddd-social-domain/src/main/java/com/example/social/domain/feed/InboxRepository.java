package com.example.social.domain.feed;

import java.util.List;

public interface InboxRepository {

    void save(InboxItem item);

    void deleteByOwnerAndPost(String ownerUserId, String postId);

    /** 游标分页：score < before 的最近 limit 条（score 降序）。before 为空取最新。 */
    List<InboxItem> pageByOwner(String ownerUserId, Long beforeScore, int limit);

    long countByOwner(String ownerUserId);
}
