package com.example.social.interfaces.web;

import com.example.social.application.relation.RelationApplicationService;
import com.example.social.domain.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 关系接口：关注/取关/粉丝列表。 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class RelationController {

    private final RelationApplicationService relationApplicationService;

    @PostMapping("/{followerId}/follow/{followeeId}")
    public ApiResponse<Void> follow(@PathVariable String followerId, @PathVariable String followeeId) {
        relationApplicationService.follow(followerId, followeeId);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/{followerId}/follow/{followeeId}")
    public ApiResponse<Void> unfollow(@PathVariable String followerId, @PathVariable String followeeId) {
        relationApplicationService.unfollow(followerId, followeeId);
        return ApiResponse.ok(null);
    }

    @GetMapping("/{userId}/following")
    public ApiResponse<List<String>> following(@PathVariable String userId) {
        return ApiResponse.ok(relationApplicationService.following(userId));
    }

    @GetMapping("/{userId}/followers")
    public ApiResponse<List<User>> followers(@PathVariable String userId) {
        return ApiResponse.ok(relationApplicationService.followerUsers(userId));
    }
}
