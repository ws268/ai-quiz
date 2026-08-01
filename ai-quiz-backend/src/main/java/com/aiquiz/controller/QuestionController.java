package com.aiquiz.controller;

import com.aiquiz.common.PageResult;
import com.aiquiz.common.Result;
import com.aiquiz.dto.QuestionDTO;
import com.aiquiz.entity.Question;
import com.aiquiz.security.UserPrincipal;
import com.aiquiz.service.QuestionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping
    public Result<Question> addQuestion(@AuthenticationPrincipal UserPrincipal principal,
                                        @Valid @RequestBody QuestionDTO dto) {
        return Result.success(questionService.addQuestion(dto, principal.getUserId()));
    }

    @PutMapping
    public Result<Void> updateQuestion(@AuthenticationPrincipal UserPrincipal principal,
                                       @Valid @RequestBody QuestionDTO dto) {
        questionService.updateQuestion(dto, principal.getUserId());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteQuestion(@AuthenticationPrincipal UserPrincipal principal,
                                       @PathVariable Long id) {
        questionService.deleteQuestion(id, principal.getUserId());
        return Result.success();
    }

    @GetMapping("/page")
    public Result<PageResult<Question>> getQuestionPage(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(questionService.getQuestionPage(type, subject, difficulty, keyword, page, size));
    }

    @GetMapping("/{id}")
    public Result<Question> getQuestionById(@PathVariable Long id) {
        return Result.success(questionService.getQuestionById(id));
    }
}
