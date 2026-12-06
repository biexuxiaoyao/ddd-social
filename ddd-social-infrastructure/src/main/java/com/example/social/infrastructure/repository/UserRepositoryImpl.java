package com.example.social.infrastructure.repository;

import com.example.social.domain.user.User;
import com.example.social.domain.user.UserRepository;
import com.example.social.infrastructure.persistence.jpa.UserJpaRepository;
import com.example.social.infrastructure.persistence.po.UserPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserJpaRepository jpa;

    @Override
    public void save(User user) {
        UserPO po = jpa.findById(user.getUserId()).orElseGet(UserPO::new);
        po.setUserId(user.getUserId());
        po.setNickname(user.getNickname());
        po.setAvatar(user.getAvatar());
        po.setBio(user.getBio());
        jpa.save(po);
    }

    @Override
    public Optional<User> find(String userId) {
        return jpa.findById(userId).map(this::toDomain);
    }

    @Override
    public List<User> findAll() {
        return jpa.findAll().stream().map(this::toDomain).toList();
    }

    private User toDomain(UserPO po) {
        return new User(po.getUserId(), po.getNickname(), po.getAvatar(), po.getBio());
    }
}
