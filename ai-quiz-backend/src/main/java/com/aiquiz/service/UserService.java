package com.aiquiz.service;

import com.aiquiz.common.PageResult;
import com.aiquiz.dto.ChangePasswordDTO;
import com.aiquiz.entity.User;

public interface UserService {
    User getCurrentUser(Long userId);
    void changePassword(Long userId, ChangePasswordDTO dto);
    PageResult<User> getUserList(String keyword, int page, int size);
    void deleteUser(Long userId);
    void updateUserRole(Long userId, String role);
}
