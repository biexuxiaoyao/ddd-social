package com.example.social.domain.feed;

import java.util.List;

/**
 * 关系读取端口（Feed 上下文对关系上下文的依赖声明）。
 * Feed 不直接依赖 FollowRepository——上下文间以端口隔离，关系模型变化不影响 Feed。
 */
public interface RelationReader {

    /** 我关注的人（拉模式需要按作者聚合）。 */
    List<String> followeesOf(String userId);

    /** 某作者的粉丝列表（推模式写扩散目标）。 */
    List<String> followersOf(String authorId);

    /** 某作者的粉丝数（推/拉路由决策依据）。 */
    int followerCountOf(String authorId);
}
