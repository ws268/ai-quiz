package com.aiquiz.controller;

import com.aiquiz.common.PageResult;
import com.aiquiz.common.Result;
import com.aiquiz.dto.ExamAssignDTO;
import com.aiquiz.dto.ExamDTO;
import com.aiquiz.entity.Exam;
import com.aiquiz.security.UserPrincipal;
import com.aiquiz.service.ExamService;
import com.aiquiz.vo.ClassVO;
import com.aiquiz.vo.ExamAssignmentVO;
import com.aiquiz.vo.ExamDetailVO;
import com.aiquiz.vo.ExamTakingVO;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @PostMapping
    public Result<Exam> createExam(@AuthenticationPrincipal UserPrincipal principal,
                                   @Valid @RequestBody ExamDTO dto) {
        return Result.success(examService.createExam(dto, principal.getUserId()));
    }

    @PutMapping
    public Result<Exam> updateExam(@AuthenticationPrincipal UserPrincipal principal,
                                   @Valid @RequestBody ExamDTO dto) {
        return Result.success(examService.updateExam(dto, principal.getUserId()));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteExam(@AuthenticationPrincipal UserPrincipal principal,
                                   @PathVariable Long id) {
        examService.deleteExam(id, principal.getUserId());
        return Result.success();
    }

    @GetMapping("/page")
    public Result<PageResult<Exam>> getExamPage(
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(examService.getExamPage(subject, keyword, page, size));
    }

    @GetMapping("/{id}")
    public Result<ExamDetailVO> getExamDetail(@PathVariable Long id) {
        return Result.success(examService.getExamDetail(id));
    }

    @GetMapping("/{id}/taking")
    public Result<ExamTakingVO> getExamForTaking(@PathVariable Long id) {
        return Result.success(examService.getExamForTaking(id));
    }

    @PostMapping("/assign")
    public Result<Void> assignToClass(@AuthenticationPrincipal UserPrincipal principal,
                                      @Valid @RequestBody ExamAssignDTO dto) {
        examService.assignToClass(dto, principal.getUserId());
        return Result.success();
    }

    @DeleteMapping("/{examId}/assign/{classId}")
    public Result<Void> unassignFromClass(@AuthenticationPrincipal UserPrincipal principal,
                                          @PathVariable Long examId,
                                          @PathVariable Long classId) {
        examService.unassignFromClass(examId, classId, principal.getUserId());
        return Result.success();
    }

    @GetMapping("/{examId}/assigned-classes")
    public Result<List<ClassVO>> getAssignedClasses(@PathVariable Long examId) {
        return Result.success(examService.getAssignedClasses(examId));
    }

    @GetMapping("/pending")
    public Result<List<ExamAssignmentVO>> getPendingExams(@AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(examService.getStudentPendingExams(principal.getUserId()));
    }
}
