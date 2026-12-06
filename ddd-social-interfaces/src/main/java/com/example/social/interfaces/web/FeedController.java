package com.example.social.interfaces.web;

import com.example.social.application.feed.FeedQueryService;
import com.example.social.application.feed.dto.FeedPageDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Feed 接口：时间线（混合推拉 + 游标分页）。 */
@RestController
@RequestMapping("/api/feed")
@RequiredArgsConstructor
public class FeedController {

    private final FeedQueryService feedQueryService;

    @GetMapping("/{userId}")
    public ApiResponse<FeedPageDTO> timeline(@PathVariable String userId,
                                             @RequestParam(required = false) String cursor,
                                             @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.ok(feedQueryService.timeline(userId, cursor, limit));
    }
}
