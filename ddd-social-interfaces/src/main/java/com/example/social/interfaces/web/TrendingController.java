package com.example.social.interfaces.web;

import com.example.social.application.trending.TrendingApplicationService;
import com.example.social.application.trending.dto.TrendingEntryDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 热榜接口。 */
@RestController
@RequestMapping("/api/trending")
@RequiredArgsConstructor
public class TrendingController {

    private final TrendingApplicationService trendingApplicationService;

    @GetMapping("/top")
    public ApiResponse<List<TrendingEntryDTO>> top(@RequestParam(defaultValue = "10") int n) {
        return ApiResponse.ok(trendingApplicationService.top(n));
    }
}
