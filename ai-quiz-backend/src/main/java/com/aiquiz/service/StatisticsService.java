package com.aiquiz.service;

import com.aiquiz.vo.StatisticsVO;
import java.util.List;

public interface StatisticsService {
    StatisticsVO getOverview();
    List<StatisticsVO.ScoreDistribution> getScoreDistribution(Long examId);
    StatisticsVO.UserProgress getUserProgress(Long userId);
}
