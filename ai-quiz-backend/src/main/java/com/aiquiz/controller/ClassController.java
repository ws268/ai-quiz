package com.aiquiz.controller;

import com.aiquiz.common.Result;
import com.aiquiz.dto.CreateClassDTO;
import com.aiquiz.dto.JoinClassDTO;
import com.aiquiz.entity.User;
import com.aiquiz.security.UserPrincipal;
import com.aiquiz.service.ClassService;
import com.aiquiz.vo.ClassVO;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/classes")
public class ClassController {

    private final ClassService classService;

    public ClassController(ClassService classService) {
        this.classService = classService;
    }

    @PostMapping
    public Result<ClassVO> createClass(@AuthenticationPrincipal UserPrincipal principal,
                                        @Valid @RequestBody CreateClassDTO dto) {
        return Result.success(classService.createClass(principal.getUserId(), dto.getClassName(), dto.getDescription()));
    }

    @GetMapping
    public Result<List<ClassVO>> getTeacherClasses(@AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(classService.getTeacherClasses(principal.getUserId()));
    }

    @GetMapping("/{id}")
    public Result<ClassVO> getClassDetail(@PathVariable Long id) {
        return Result.success(classService.getClassDetail(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteClass(@AuthenticationPrincipal UserPrincipal principal,
                                     @PathVariable Long id) {
        classService.deleteClass(principal.getUserId(), id);
        return Result.success();
    }

    @GetMapping("/{id}/students")
    public Result<List<User>> getClassStudents(@PathVariable Long id) {
        return Result.success(classService.getClassStudents(id));
    }

    @DeleteMapping("/{id}/students/{studentId}")
    public Result<Void> removeStudent(@AuthenticationPrincipal UserPrincipal principal,
                                       @PathVariable Long id,
                                       @PathVariable Long studentId) {
        classService.removeStudent(principal.getUserId(), id, studentId);
        return Result.success();
    }

    @PostMapping("/join")
    public Result<ClassVO> joinClass(@AuthenticationPrincipal UserPrincipal principal,
                                      @Valid @RequestBody JoinClassDTO dto) {
        return Result.success(classService.joinClass(principal.getUserId(), dto.getInviteCode()));
    }

    @GetMapping("/my")
    public Result<List<ClassVO>> getMyClasses(@AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(classService.getMyClasses(principal.getUserId()));
    }

    @DeleteMapping("/{id}/leave")
    public Result<Void> leaveClass(@AuthenticationPrincipal UserPrincipal principal,
                                   @PathVariable Long id) {
        classService.leaveClass(principal.getUserId(), id);
        return Result.success();
    }
}
