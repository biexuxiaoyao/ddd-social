package com.example.social.interfaces.web;

import com.example.social.application.user.UserService;
import com.example.social.domain.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 用户接口（事务脚本风格）。 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    public record RegisterCommand(String nickname, String avatar, String bio) {
    }

    @PostMapping
    public ApiResponse<String> register(@RequestBody RegisterCommand command) {
        return ApiResponse.ok(userService.register(command.nickname(), command.avatar(), command.bio()));
    }

    @GetMapping
    public ApiResponse<List<User>> list() {
        return ApiResponse.ok(userService.list());
    }
}
