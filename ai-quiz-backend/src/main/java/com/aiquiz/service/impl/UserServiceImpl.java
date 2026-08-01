package com.aiquiz.service.impl;

import com.aiquiz.common.PageResult;
import com.aiquiz.dto.ChangePasswordDTO;
import com.aiquiz.entity.User;
import com.aiquiz.mapper.UserMapper;
import com.aiquiz.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User getCurrentUser(Long userId) {
        return userMapper.findById(userId);
    }

    @Override
    public void changePassword(Long userId, ChangePasswordDTO dto) {
        User user = userMapper.findById(userId);
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.update(user);
    }

    @Override
    public PageResult<User> getUserList(String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<User> users = userMapper.findByPage(keyword, offset, size);
        long total = userMapper.countByCondition(keyword);
        return PageResult.of(users, total, size, page);
    }

    @Override
    public void deleteUser(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if ("ADMIN".equals(user.getRole()) || "TEACHER".equals(user.getRole())) {
            throw new RuntimeException("不能删除管理员和教师账号");
        }
        userMapper.deleteById(userId);
    }

    @Override
    public void updateUserRole(Long userId, String role) {
        if (!"STUDENT".equals(role) && !"TEACHER".equals(role) && !"ADMIN".equals(role)) {
            throw new RuntimeException("无效的角色，有效角色: STUDENT, TEACHER, ADMIN");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        User update = new User();
        update.setId(userId);
        update.setRole(role);
        userMapper.update(update);
    }
}
