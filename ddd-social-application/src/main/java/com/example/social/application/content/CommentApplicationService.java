package com.example.social.application.content;

import com.example.social.domain.content.Comment;
import com.example.social.domain.content.CommentFactory;
import com.example.social.domain.content.CommentRepository;
import com.example.social.domain.content.PostRepository;
import com.example.social.domain.shared.ResourceNotFoundException;
import com.example.social.domain.shared.event.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 评论应用服务：创建（根/回复）→ 计数投影 → 热度计分事件。 */
@Service
@RequiredArgsConstructor
public class CommentApplicationService {

    private final CommentRepository commentRepository;
    private final CommentFactory commentFactory;
    private final PostRepository postRepository;
    private final DomainEventPublisher domainEventPublisher;

    @Transactional
    public String comment(String postId, String authorId, String content) {
        postRepository.find(postId)
                .orElseThrow(() -> new ResourceNotFoundException("动态不存在: " + postId));
        Comment comment = commentFactory.createRoot(postId, authorId, content);
        commentRepository.save(comment);
        domainEventPublisher.publish(comment.toCreatedEvent());
        return comment.getId();
    }

    @Transactional
    public String reply(String postId, String authorId, String rootCommentId,
                        String replyToUserId, String content) {
        postRepository.find(postId)
                .orElseThrow(() -> new ResourceNotFoundException("动态不存在: " + postId));
        Comment root = commentRepository.find(rootCommentId)
                .orElseThrow(() -> new ResourceNotFoundException("根评论不存在: " + rootCommentId));
        if (!root.getPostId().equals(postId)) {
            throw new ResourceNotFoundException("回复的根评论不属于该动态");
        }
        Comment comment = commentFactory.createReply(postId, authorId, content, rootCommentId, replyToUserId);
        commentRepository.save(comment);
        domainEventPublisher.publish(comment.toCreatedEvent());
        return comment.getId();
    }
}
