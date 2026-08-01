package com.aiquiz.service;

import com.aiquiz.vo.ClassVO;
import com.aiquiz.entity.User;
import java.util.List;

public interface ClassService {
    ClassVO createClass(Long teacherId, String className, String description);
    List<ClassVO> getTeacherClasses(Long teacherId);
    ClassVO getClassDetail(Long classId);
    void deleteClass(Long teacherId, Long classId);
    List<User> getClassStudents(Long classId);
    void removeStudent(Long teacherId, Long classId, Long studentId);
    ClassVO joinClass(Long studentId, String inviteCode);
    List<ClassVO> getMyClasses(Long studentId);
    void leaveClass(Long studentId, Long classId);
}
