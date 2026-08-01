package com.aiquiz.service;

import com.aiquiz.dto.LoginDTO;
import com.aiquiz.dto.RegisterDTO;
import com.aiquiz.vo.LoginVO;

public interface AuthService {
    LoginVO register(RegisterDTO dto);
    LoginVO login(LoginDTO dto);
}
