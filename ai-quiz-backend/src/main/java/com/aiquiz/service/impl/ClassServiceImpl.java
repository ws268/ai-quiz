package com.aiquiz.service.impl;

import com.aiquiz.entity.ClassInfo;
import com.aiquiz.entity.ClassStudent;
import com.aiquiz.entity.Homework;
import com.aiquiz.entity.HomeworkRecord;
import com.aiquiz.entity.User;
import com.aiquiz.mapper.*;
import com.aiquiz.service.ClassService;
import com.aiquiz.vo.ClassVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class ClassServiceImpl implements ClassService {

    private final ClassInfoMapper classInfoMapper;
    private final ClassStudentMapper classStudentMapper;
    private final UserMapper userMapper;
    private final ExamAssignmentMapper examAssignmentMapper;
    private final HomeworkMapper homeworkMapper;
    private final HomeworkQuestionMapper homeworkQuestionMapper;
    private final HomeworkRecordMapper homeworkRecordMapper;
    private final HomeworkAnswerMapper homeworkAnswerMapper;

    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 6;
    private final Random random = new SecureRandom();

    public ClassServiceImpl(ClassInfoMapper classInfoMapper, ClassStudentMapper classStudentMapper,
                            UserMapper userMapper, ExamAssignmentMapper examAssignmentMapper,
                            HomeworkMapper homeworkMapper, HomeworkQuestionMapper homeworkQuestionMapper,
                            HomeworkRecordMapper homeworkRecordMapper, HomeworkAnswerMapper homeworkAnswerMapper) {
        this.classInfoMapper = classInfoMapper;
        this.classStudentMapper = classStudentMapper;
        this.userMapper = userMapper;
        this.examAssignmentMapper = examAssignmentMapper;
        this.homeworkMapper = homeworkMapper;
        this.homeworkQuestionMapper = homeworkQuestionMapper;
        this.homeworkRecordMapper = homeworkRecordMapper;
        this.homeworkAnswerMapper = homeworkAnswerMapper;
    }

    @Override
    public ClassVO createClass(Long teacherId, String className, String description) {
        ClassInfo classInfo = new ClassInfo();
        classInfo.setTeacherId(teacherId);
        classInfo.setClassName(className);
        classInfo.setDescription(description);
        classInfo.setInviteCode(generateInviteCode());
        classInfoMapper.insert(classInfo);
        return toVO(classInfo);
    }

    @Override
    public List<ClassVO> getTeacherClasses(Long teacherId) {
        List<ClassInfo> list = classInfoMapper.findByTeacherId(teacherId);
        List<ClassVO> result = new ArrayList<>();
        for (ClassInfo ci : list) {
            result.add(toVO(ci));
        }
        return result;
    }

    @Override
    public ClassVO getClassDetail(Long classId) {
        ClassInfo ci = classInfoMapper.findById(classId);
        if (ci == null) {
            throw new RuntimeException("班级不存在");
        }
        return toVO(ci);
    }

    @Override
    @Transactional
    public void deleteClass(Long teacherId, Long classId) {
        ClassInfo ci = classInfoMapper.findById(classId);
        if (ci == null) {
            throw new RuntimeException("班级不存在");
        }
        if (!ci.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("只能删除自己创建的班级");
        }
        // Clean up exam assignments
        examAssignmentMapper.deleteByClassId(classId);
        // Clean up homeworks and their questions/records/answers
        List<Homework> homeworks = homeworkMapper.findAllByClassId(classId);
        for (Homework hw : homeworks) {
            List<HomeworkRecord> records = homeworkRecordMapper.findByHomeworkId(hw.getId());
            for (HomeworkRecord record : records) {
                homeworkAnswerMapper.deleteByRecordId(record.getId());
            }
            homeworkRecordMapper.deleteByHomeworkId(hw.getId());
            homeworkQuestionMapper.deleteByHomeworkId(hw.getId());
        }
        homeworkMapper.deleteByClassId(classId);
        // Clean up students and class
        classStudentMapper.deleteByClassId(classId);
        classInfoMapper.deleteById(classId);
    }

    @Override
    public List<User> getClassStudents(Long classId) {
        List<ClassStudent> csList = classStudentMapper.findByClassId(classId);
        List<User> students = new ArrayList<>();
        for (ClassStudent cs : csList) {
            User user = userMapper.findById(cs.getStudentId());
            if (user != null) {
                user.setPassword(null);
                students.add(user);
            }
        }
        return students;
    }

    @Override
    public void removeStudent(Long teacherId, Long classId, Long studentId) {
        ClassInfo ci = classInfoMapper.findById(classId);
        if (ci == null || !ci.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("无权操作此班级");
        }
        classStudentMapper.deleteByClassAndStudent(classId, studentId);
    }

    @Override
    public ClassVO joinClass(Long studentId, String inviteCode) {
        ClassInfo ci = classInfoMapper.findByInviteCode(inviteCode.trim().toUpperCase());
        if (ci == null) {
            throw new RuntimeException("邀请码无效，未找到对应班级");
        }

        List<ClassStudent> existing = classStudentMapper.findByClassId(ci.getId());
        boolean alreadyJoined = existing.stream().anyMatch(cs -> cs.getStudentId().equals(studentId));
        if (alreadyJoined) {
            throw new RuntimeException("你已加入该班级");
        }

        ClassStudent cs = new ClassStudent();
        cs.setClassId(ci.getId());
        cs.setStudentId(studentId);
        classStudentMapper.insert(cs);

        return toVO(ci);
    }

    @Override
    public List<ClassVO> getMyClasses(Long studentId) {
        List<ClassStudent> csList = classStudentMapper.findByStudentId(studentId);
        List<ClassVO> result = new ArrayList<>();
        for (ClassStudent cs : csList) {
            ClassInfo ci = classInfoMapper.findById(cs.getClassId());
            if (ci != null) {
                result.add(toVO(ci));
            }
        }
        return result;
    }

    @Override
    public void leaveClass(Long studentId, Long classId) {
        ClassInfo ci = classInfoMapper.findById(classId);
        if (ci == null) {
            throw new RuntimeException("班级不存在");
        }
        classStudentMapper.deleteByClassAndStudent(classId, studentId);
    }

    private String generateInviteCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return code.toString();
    }

    private ClassVO toVO(ClassInfo ci) {
        ClassVO vo = new ClassVO();
        vo.setId(ci.getId());
        vo.setClassName(ci.getClassName());
        vo.setInviteCode(ci.getInviteCode());
        vo.setDescription(ci.getDescription());
        vo.setCreateTime(ci.getCreateTime());

        int count = classStudentMapper.countByClassId(ci.getId());
        vo.setStudentCount(count);

        User teacher = userMapper.findById(ci.getTeacherId());
        vo.setTeacherName(teacher != null ? teacher.getNickname() : "未知");
        return vo;
    }
}
