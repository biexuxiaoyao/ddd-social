package com.example.social.bootstrap;

import com.example.social.application.integration.OutboxPort;
import com.example.social.application.relation.RelationApplicationService;
import com.example.social.application.user.UserService;
import com.example.social.application.content.PostApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 社交演示数据：
 * U001 普通用户（粉丝 0 → 推模式）、U002 大V明星（粉丝 3+ → 拉模式），
 * U003/U004/U005 粉丝。推拉阈值 social.feed.push-threshold=3。
 */
@Component
@RequiredArgsConstructor
public class SocialDataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final RelationApplicationService relationApplicationService;
    private final PostApplicationService postApplicationService;
    private final OutboxPort outboxService;

    @Override
    @Transactional
    public void run(String... args) {
        if (!userService.list().isEmpty()) {
            return;
        }
        userService.register("张小凡", "avatar-u001", "普通人一枚");
        userService.register("明星老王", "avatar-u002", "大V明星，粉丝众多");
        userService.register("路人甲", "avatar-u003", "吃瓜群众");
        userService.register("路人乙", "avatar-u004", "潜水员");
        userService.register("路人丙", "avatar-u005", "点赞机器");

        // U002 获得三个粉丝 → 超过阈值成为大V（拉模式）
        relationApplicationService.follow("U001", "U002");
        relationApplicationService.follow("U003", "U002");
        relationApplicationService.follow("U004", "U002");
        // U001 关注 U003（普通用户 → 推模式）与 U002
        relationApplicationService.follow("U001", "U003");

        // U003 发一条动态（推模式：扩散到粉丝 U001 收件箱）
        postApplicationService.publish("U003", "今天天气真好，出来晒太阳了~", "PUBLIC");
        // U002 发两条动态（大V：不写扩散，读时拉取）
        postApplicationService.publish("U002", "官宣：新专辑下个月发布！", "PUBLIC");
        postApplicationService.publish("U002", "感谢大家一直以来的支持。", "PUBLIC");
    }
}
