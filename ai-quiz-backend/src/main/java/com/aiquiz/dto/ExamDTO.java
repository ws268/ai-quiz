package com.aiquiz.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class ExamDTO {
    private Long id;
    @NotBlank(message = "试卷标题不能为空")
    private String title;
    private String subject;
    @NotNull(message = "总分不能为空")
    private Integer totalScore;
    @NotNull(message = "考试时长不能为空")
    private Integer duration;
    @NotEmpty(message = "试卷题目不能为空")
    private List<ExamQuestionDTO> questions;

    @Data
    public static class ExamQuestionDTO {
        private Long questionId;
        private Integer score;
        private Integer sortOrder;
    }
}
