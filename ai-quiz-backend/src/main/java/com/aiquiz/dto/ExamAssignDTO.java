package com.aiquiz.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
public class ExamAssignDTO {
    @NotNull(message = "试卷不能为空")
    private Long examId;
    @NotNull(message = "班级不能为空")
    private Long classId;
    private Date deadline;
}
