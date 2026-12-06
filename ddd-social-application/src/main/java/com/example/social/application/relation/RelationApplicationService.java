package com.example.social.application.relation;

import com.example.social.domain.relation.FollowRecord;
import com.example.social.domain.relation.FollowRepository;
import com.example.social.domain.shared.DomainException;
import com.example.social.domain.user.User;
import com.example.social.domain.user.UserRepository;
import com.example.social.domain.shared.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * 关注关系应用服务（事务脚本）。
 * 规则稀疏（不能关注自己/重复），不配聚合；高并发保护靠 DB 唯一索引兜底。
 */
@Service
@RequiredArgsConstructor
public class RelationApplicationService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;

    @Transactional
    public void follow(String followerId, String followeeId) {
        if (followerId.equals(followeeId)) {
            throw new DomainException("不能关注自己");
        }
        userRepository.find(followerId).orElseThrow(() -> new ResourceNotFoundException("关注者不存在: " + followerId));
        userRepository.find(followeeId).orElseThrow(() -> new ResourceNotFoundException("被关注者不存在: " + followeeId));
        if (followRepository.find(followerId, followeeId).isPresent()) {
            throw new DomainException("已关注，请勿重复操作");
        }
        followRepository.save(FollowRecord.create(followerId, followeeId, Instant.now()));
    }

    @Transactional
    public void unfollow(String followerId, String followeeId) {
        followRepository.find(followerId, followeeId).ifPresent(followRepository::delete);
    }

    @Transactional(readOnly = true)
    public List<String> following(String userId) {
        return followRepository.findByFollower(userId).stream().map(FollowRecord::getFolloweeId).toList();
    }

    @Transactional(readOnly = true)
    public List<String> followers(String userId) {
        return followRepository.findByFollowee(userId).stream().map(FollowRecord::getFollowerId).toList();
    }

    @Transactional(readOnly = true)
    public List<User> followerUsers(String userId) {
        return followers(userId).stream()
                .map(id -> userRepository.find(id).orElse(null))
                .filter(java.util.Objects::nonNull).toList();
    }
}
