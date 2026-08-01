package com.aiquiz.controller;

import com.aiquiz.common.PageResult;
import com.aiquiz.common.Result;
import com.aiquiz.dto.HomeworkDTO;
import com.aiquiz.dto.SubmitHomeworkDTO;
import com.aiquiz.security.UserPrincipal;
import com.aiquiz.service.HomeworkService;
import com.aiquiz.vo.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
public class HomeworkController {

    private final HomeworkService homeworkService;

    public HomeworkController(HomeworkService homeworkService) {
        this.homeworkService = homeworkService;
    }

    @PostMapping("/api/homeworks")
    public Result<HomeworkDetailVO> createHomework(@AuthenticationPrincipal UserPrincipal principal,
                                                    @Valid @RequestBody HomeworkDTO dto) {
        return Result.success(homeworkService.createHomework(dto, principal.getUserId()));
    }

    @PutMapping("/api/homeworks")
    public Result<HomeworkDetailVO> updateHomework(@AuthenticationPrincipal UserPrincipal principal,
                                                    @Valid @RequestBody HomeworkDTO dto) {
        return Result.success(homeworkService.updateHomework(dto, principal.getUserId()));
    }

    @DeleteMapping("/api/homeworks/{id}")
    public Result<Void> deleteHomework(@AuthenticationPrincipal UserPrincipal principal,
                                        @PathVariable Long id) {
        homeworkService.deleteHomework(id, principal.getUserId());
        return Result.success();
    }

    @GetMapping("/api/homeworks/pending")
    public Result<List<HomeworkVO>> getPendingHomeworks(@AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(homeworkService.getStudentPendingHomeworks(principal.getUserId()));
    }

    @GetMapping("/api/homeworks")
    public Result<PageResult<HomeworkVO>> getHomeworkList(@RequestParam Long classId,
                                                           @RequestParam(defaultValue = "1") int page,
                                                           @RequestParam(defaultValue = "10") int size) {
        return Result.success(homeworkService.getHomeworkList(classId, page, size));
    }

    @GetMapping("/api/homeworks/{id}")
    public Result<HomeworkDetailVO> getHomeworkDetail(@PathVariable Long id) {
        return Result.success(homeworkService.getHomeworkDetail(id));
    }

    @GetMapping("/api/homeworks/{id}/taking")
    public Result<HomeworkDetailVO> getHomeworkForTaking(@PathVariable Long id) {
        return Result.success(homeworkService.getHomeworkForTaking(id));
    }

    @PostMapping("/api/homeworks/{id}/start")
    public Result<Object> startHomework(@AuthenticationPrincipal UserPrincipal principal,
                                         @PathVariable Long id) {
        return Result.success(homeworkService.startHomework(id, principal.getUserId()));
    }

    @PostMapping("/api/homework-records/{recordId}/submit")
    public Result<HomeworkResultVO> submitHomework(@AuthenticationPrincipal UserPrincipal principal,
                                                    @PathVariable Long recordId,
                                                    @Valid @RequestBody SubmitHomeworkDTO dto) {
        return Result.success(homeworkService.submitHomework(recordId, dto, principal.getUserId()));
    }

    @GetMapping("/api/homework-records/{recordId}/result")
    public Result<HomeworkResultVO> getHomeworkResult(@AuthenticationPrincipal UserPrincipal principal,
                                                       @PathVariable Long recordId) {
        return Result.success(homeworkService.getHomeworkResult(recordId, principal.getUserId()));
    }

    @GetMapping("/api/homeworks/{id}/review")
    public Result<List<HomeworkStudentVO>> getHomeworkReview(@PathVariable Long id) {
        return Result.success(homeworkService.getHomeworkReview(id));
    }

    @GetMapping("/api/homeworks/{id}/wrong-stats")
    public Result<List<WrongAnswerStatVO>> getHomeworkWrongStats(@PathVariable Long id) {
        return Result.success(homeworkService.getHomeworkWrongStats(id));
    }

}
