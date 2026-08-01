package com.aiquiz.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class StudentProfileVO {
    private Long studentId;
    private String studentName;
    private Integer totalQuestions;
    private Integer correctQuestions;
    private BigDecimal avgScore;
    private List<KnowledgePointItem> knowledgePoints;

    @Data
    public static class KnowledgePointItem {
        private String pointName;
        private Integer totalCount;
        private Integer correctCount;
        private Double masteryRate;
    }
}
