package com.aiquiz.service;

import com.aiquiz.common.PageResult;
import com.aiquiz.dto.HomeworkDTO;
import com.aiquiz.dto.SubmitHomeworkDTO;
import com.aiquiz.vo.*;

public interface HomeworkService {
    HomeworkDetailVO createHomework(HomeworkDTO dto, Long teacherId);
    HomeworkDetailVO updateHomework(HomeworkDTO dto, Long teacherId);
    void deleteHomework(Long homeworkId, Long teacherId);
    PageResult<HomeworkVO> getHomeworkList(Long classId, int page, int size);
    HomeworkDetailVO getHomeworkDetail(Long homeworkId);
    HomeworkDetailVO getHomeworkForTaking(Long homeworkId);
    Object startHomework(Long homeworkId, Long studentId);
    HomeworkResultVO submitHomework(Long recordId, SubmitHomeworkDTO dto, Long studentId);
    HomeworkResultVO getHomeworkResult(Long recordId, Long userId);
    java.util.List<HomeworkStudentVO> getHomeworkReview(Long homeworkId);
    java.util.List<WrongAnswerStatVO> getHomeworkWrongStats(Long homeworkId);
    java.util.List<HomeworkVO> getStudentPendingHomeworks(Long studentId);
}
