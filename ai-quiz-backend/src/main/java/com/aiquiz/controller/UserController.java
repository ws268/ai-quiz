package com.aiquiz.controller;

import com.aiquiz.common.PageResult;
import com.aiquiz.common.Result;
import com.aiquiz.dto.ChangePasswordDTO;
import com.aiquiz.entity.User;
import com.aiquiz.security.UserPrincipal;
import com.aiquiz.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/user/info")
    public Result<User> getUserInfo(@AuthenticationPrincipal UserPrincipal principal) {
        return Result.success(userService.getCurrentUser(principal.getUserId()));
    }

    @PutMapping("/user/password")
    public Result<Void> changePassword(@AuthenticationPrincipal UserPrincipal principal,
                                       @Valid @RequestBody ChangePasswordDTO dto) {
        userService.changePassword(principal.getUserId(), dto);
        return Result.success();
    }

    @GetMapping("/admin/users")
    public Result<PageResult<User>> getUserList(@RequestParam(required = false) String keyword,
                                                @RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return Result.success(userService.getUserList(keyword, page, size));
    }

    @DeleteMapping("/admin/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @PutMapping("/admin/users/{id}/role")
    public Result<Void> updateUserRole(@PathVariable Long id, @RequestParam String role) {
        userService.updateUserRole(id, role);
        return Result.success();
    }
}
