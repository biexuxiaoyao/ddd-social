package com.example.social.domain.content;

import java.util.List;
import java.time.Instant;
import java.util.Optional;

public interface PostRepository {

    void save(Post post);

    Optional<Post> find(String postId);

    /** 拉模式：作者最近动态（按发布时间倒序，limit 截断）。 */
    List<Post> findRecentByAuthor(String authorId, int limit);

    /** 拉模式游标页：before 之前的动态（时间倒序）。 */
    List<Post> findByAuthorBefore(String authorId, Instant before, int limit);
}
