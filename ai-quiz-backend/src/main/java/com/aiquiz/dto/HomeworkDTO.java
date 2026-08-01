package com.aiquiz.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
public class HomeworkDTO {
    private Long id;
    @NotNull(message = "班级不能为空")
    private Long classId;
    @NotBlank(message = "作业标题不能为空")
    private String title;
    private String subject;
    @NotNull(message = "截止时间不能为空")
    private Date deadline;
    @NotEmpty(message = "题目不能为空")
    private List<HomeworkQuestionItem> questions;

    @Data
    public static class HomeworkQuestionItem {
        private Long questionId;
        private Integer score;
        private Integer sortOrder;
    }
}
