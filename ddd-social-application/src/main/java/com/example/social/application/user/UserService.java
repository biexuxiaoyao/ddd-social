package com.example.social.application.user;

import com.example.social.domain.user.User;
import com.example.social.domain.user.UserRepository;
import com.example.social.domain.shared.DomainException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/** 用户服务——事务脚本风格（非 DDD 示范，见建模决策表）。 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AtomicLong seq = new AtomicLong();

    @Transactional
    public String register(String nickname, String avatar, String bio) {
        String userId = "U%03d".formatted(seq.incrementAndGet());
        userRepository.save(new User(userId, nickname, avatar, bio));
        return userId;
    }

    @Transactional(readOnly = true)
    public List<User> list() {
        return userRepository.findAll();
    }
}
