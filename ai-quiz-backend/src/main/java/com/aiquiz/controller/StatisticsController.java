package com.aiquiz.controller;

import com.aiquiz.common.Result;
import com.aiquiz.security.UserPrincipal;
import com.aiquiz.service.StatisticsService;
import com.aiquiz.vo.StatisticsVO;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/overview")
    public Result<StatisticsVO> getOverview() {
        return Result.success(statisticsService.getOverview());
    }

    @GetMapping("/score/{examId}")
    public Result<List<StatisticsVO.ScoreDistribution>> getScoreDistribution(@PathVariable Long examId) {
        return Result.success(statisticsService.getScoreDistribution(examId));
    }

    @GetMapping("/user-progress")
    public Result<StatisticsVO.UserProgress> getUserProgress(@AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(statisticsService.getUserProgress(principal.getUserId()));
    }
}
