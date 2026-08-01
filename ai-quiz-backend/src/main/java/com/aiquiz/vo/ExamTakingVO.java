package com.aiquiz.vo;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class ExamTakingVO {
    private Long id;
    private String title;
    private String subject;
    private Integer totalScore;
    private Integer duration;
    private Date createTime;
    private List<TakingQuestionVO> questions;

    @Data
    public static class TakingQuestionVO {
        private Long id;
        private String type;
        private String subject;
        private Integer difficulty;
        private String content;
        private String optionsJson;
        // 注意：不包含 answer 和 analysis，防止作弊
    }
}
