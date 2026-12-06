package com.example.social.interfaces.web;

import com.example.social.application.content.CommentApplicationService;
import com.example.social.application.content.ContentQueryService;
import com.example.social.application.content.PostApplicationService;
import com.example.social.application.interaction.InteractionApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** 内容接口：发帖（限流+机审）/ 详情（缓存三问题）/ 点赞 / 评论。 */
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostApplicationService postApplicationService;
    private final ContentQueryService contentQueryService;
    private final InteractionApplicationService interactionApplicationService;
    private final CommentApplicationService commentApplicationService;

    public record PublishCommand(String authorId, String content, String visibility) {
    }

    public record CommentCommand(String authorId, String content) {
    }

    public record ReplyCommand(String authorId, String rootCommentId, String replyToUserId, String content) {
    }

    /** 发布动态：频控防刷 → 内容机审（熔断限流）→ 状态机发布 → Feed 扩散事件。 */
    @PostMapping
    public ApiResponse<String> publish(@RequestBody PublishCommand command) {
        return ApiResponse.ok(postApplicationService.publish(command.authorId(), command.content(),
                command.visibility() == null ? "PUBLIC" : command.visibility()));
    }

    /** 动态详情：布隆防穿透 + Singleflight 防击穿 + TTL 抖动防雪崩。 */
    @GetMapping("/{postId}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable String postId) {
        return ApiResponse.ok(contentQueryService.getPostDetail(postId));
    }

    @PostMapping("/{postId}/like")
    public ApiResponse<Long> like(@PathVariable String postId, @RequestParam String userId) {
        return ApiResponse.ok(interactionApplicationService.like(userId, postId));
    }

    @DeleteMapping("/{postId}/like")
    public ApiResponse<Long> unlike(@PathVariable String postId, @RequestParam String userId) {
        return ApiResponse.ok(interactionApplicationService.unlike(userId, postId));
    }

    @GetMapping("/{postId}/like-count")
    public ApiResponse<Long> likeCount(@PathVariable String postId) {
        return ApiResponse.ok(interactionApplicationService.likeCount(postId));
    }

    @PostMapping("/{postId}/comments")
    public ApiResponse<String> comment(@PathVariable String postId, @RequestBody CommentCommand command) {
        return ApiResponse.ok(commentApplicationService.comment(postId, command.authorId(), command.content()));
    }

    @PostMapping("/{postId}/comments/reply")
    public ApiResponse<String> reply(@PathVariable String postId, @RequestBody ReplyCommand command) {
        return ApiResponse.ok(commentApplicationService.reply(postId, command.authorId(),
                command.rootCommentId(), command.replyToUserId(), command.content()));
    }

    @GetMapping("/{postId}/comments")
    public ApiResponse<List<Map<String, Object>>> comments(@PathVariable String postId) {
        return ApiResponse.ok(contentQueryService.commentsOf(postId));
    }

    /** 下架（合规演示）。 */
    @DeleteMapping("/{postId}")
    public ApiResponse<Void> remove(@PathVariable String postId, @RequestParam String reason) {
        postApplicationService.remove(postId, reason);
        return ApiResponse.ok(null);
    }
}
