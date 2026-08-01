package com.aiquiz.controller;

import com.aiquiz.common.PageResult;
import com.aiquiz.common.Result;
import com.aiquiz.dto.SubmitAnswerDTO;
import com.aiquiz.entity.ExamRecord;
import com.aiquiz.security.UserPrincipal;
import com.aiquiz.service.ExamRecordService;
import com.aiquiz.vo.ExamRecordVO;
import com.aiquiz.vo.ExamResultVO;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/exam-records")
public class ExamRecordController {

    private final ExamRecordService examRecordService;

    public ExamRecordController(ExamRecordService examRecordService) {
        this.examRecordService = examRecordService;
    }

    @PostMapping("/start/{examId}")
    public Result<ExamRecord> startExam(@AuthenticationPrincipal UserPrincipal principal,
                                        @PathVariable Long examId) {
        return Result.success(examRecordService.startExam(examId, principal.getUserId()));
    }

    @PostMapping("/submit/{recordId}")
    public Result<ExamResultVO> submitExam(@AuthenticationPrincipal UserPrincipal principal,
                                           @PathVariable Long recordId,
                                           @Valid @RequestBody SubmitAnswerDTO dto) {
        return Result.success(examRecordService.submitExam(recordId, dto, principal.getUserId()));
    }

    @GetMapping("/{recordId}/result")
    public Result<ExamResultVO> getResult(@AuthenticationPrincipal UserPrincipal principal,
                                          @PathVariable Long recordId) {
        return Result.success(examRecordService.getResult(recordId, principal.getUserId()));
    }

    @GetMapping("/my")
    public Result<PageResult<ExamRecordVO>> getMyRecords(@AuthenticationPrincipal UserPrincipal principal,
                                                          @RequestParam(defaultValue = "1") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        return Result.success(examRecordService.getMyRecords(principal.getUserId(), page, size));
    }
}
