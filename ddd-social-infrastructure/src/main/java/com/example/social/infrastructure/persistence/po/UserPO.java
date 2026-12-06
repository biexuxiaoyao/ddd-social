package com.example.social.infrastructure.persistence.po;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "t_user")
public class UserPO {

    @Id
    @Column(name = "user_id", length = 32)
    private String userId;

    @Column(length = 64)
    private String nickname;

    @Column(length = 255)
    private String avatar;

    @Column(length = 255)
    private String bio;
}
