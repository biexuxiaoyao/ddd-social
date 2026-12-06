package com.example.social.infrastructure.persistence.jpa;

import com.example.social.infrastructure.persistence.po.UserPO;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserJpaRepository extends JpaRepository<UserPO, String> {
}
