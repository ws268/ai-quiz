package com.aiquiz.vo;

import lombok.Data;
import java.util.List;

@Data
public class StatisticsVO {
    private long totalUsers;
    private long totalQuestions;
    private long totalExams;
    private long totalRecords;

    @Data
    public static class ScoreDistribution {
        private String range;
        private long count;
    }

    @Data
    public static class UserProgress {
        private long totalAttempts;
        private double avgScore;
        private double maxScore;
        private double minScore;
    }
}
