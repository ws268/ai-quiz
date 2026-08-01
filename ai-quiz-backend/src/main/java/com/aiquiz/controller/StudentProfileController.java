package com.aiquiz.controller;

import com.aiquiz.common.Result;
import com.aiquiz.dto.PracticeSubmitDTO;
import com.aiquiz.entity.Question;
import com.aiquiz.security.UserPrincipal;
import com.aiquiz.service.StudentProfileService;
import com.aiquiz.vo.StudentProfileVO;
import com.aiquiz.vo.WrongAnswerStatVO;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class StudentProfileController {

    private final StudentProfileService studentProfileService;

    public StudentProfileController(StudentProfileService studentProfileService) {
        this.studentProfileService = studentProfileService;
    }

    @GetMapping("/my")
    public Result<StudentProfileVO> getMyProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(studentProfileService.getMyProfile(principal.getUserId()));
    }

    @GetMapping("/{studentId}")
    public Result<StudentProfileVO> getStudentProfile(@PathVariable Long studentId) {
        return Result.success(studentProfileService.getStudentProfile(studentId));
    }

    @GetMapping("/weak-questions")
    public Result<List<Question>> getWeakQuestions(@AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(studentProfileService.getWeakQuestions(principal.getUserId()));
    }

    @PostMapping("/submit-practice")
    public Result<StudentProfileVO> submitPractice(@AuthenticationPrincipal UserPrincipal principal,
                                                    @RequestBody PracticeSubmitDTO dto) {
        return Result.success(studentProfileService.submitPractice(principal.getUserId(), dto));
    }

    @GetMapping("/exam/{examId}/wrong-stats")
    public Result<List<WrongAnswerStatVO>> getExamWrongStats(@PathVariable Long examId) {
        return Result.success(studentProfileService.getExamWrongStats(examId));
    }

    @GetMapping("/class/{classId}/students")
    public Result<List<StudentProfileVO>> getClassStudentProfiles(@PathVariable Long classId) {
        return Result.success(studentProfileService.getClassStudentProfiles(classId));
    }
}
