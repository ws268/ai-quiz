package com.aiquiz.controller;

import com.aiquiz.common.Result;
import com.aiquiz.dto.LoginDTO;
import com.aiquiz.dto.RegisterDTO;
import com.aiquiz.service.AuthService;
import com.aiquiz.vo.LoginVO;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.success(authService.register(dto));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }
}
