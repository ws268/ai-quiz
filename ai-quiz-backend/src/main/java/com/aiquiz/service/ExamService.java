package com.aiquiz.service;

import com.aiquiz.common.PageResult;
import com.aiquiz.dto.ExamAssignDTO;
import com.aiquiz.dto.ExamDTO;
import com.aiquiz.vo.ClassVO;
import com.aiquiz.vo.ExamAssignmentVO;
import com.aiquiz.vo.ExamDetailVO;
import com.aiquiz.vo.ExamTakingVO;
import com.aiquiz.entity.Exam;

import java.util.List;

public interface ExamService {
    Exam createExam(ExamDTO dto, Long userId);
    Exam updateExam(ExamDTO dto, Long userId);
    void deleteExam(Long id, Long userId);
    PageResult<Exam> getExamPage(String subject, String keyword, int page, int size);
    ExamDetailVO getExamDetail(Long id);
    ExamTakingVO getExamForTaking(Long id);
    void assignToClass(ExamAssignDTO dto, Long teacherId);
    void unassignFromClass(Long examId, Long classId, Long teacherId);
    List<ClassVO> getAssignedClasses(Long examId);
    List<ExamAssignmentVO> getStudentPendingExams(Long studentId);
}
