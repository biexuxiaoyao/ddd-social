package com.example.social.domain.user;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    void save(User user);

    Optional<User> find(String userId);

    List<User> findAll();
}
