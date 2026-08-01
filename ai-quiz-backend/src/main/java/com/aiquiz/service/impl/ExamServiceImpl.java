package com.aiquiz.service.impl;

import com.aiquiz.common.PageResult;
import com.aiquiz.dto.ExamAssignDTO;
import com.aiquiz.dto.ExamDTO;
import com.aiquiz.entity.*;
import com.aiquiz.mapper.*;
import com.aiquiz.service.ExamService;
import com.aiquiz.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExamServiceImpl implements ExamService {

    private final ExamMapper examMapper;
    private final ExamQuestionMapper examQuestionMapper;
    private final QuestionMapper questionMapper;
    private final ExamAssignmentMapper examAssignmentMapper;
    private final ClassInfoMapper classInfoMapper;
    private final ClassStudentMapper classStudentMapper;
    private final ExamRecordMapper examRecordMapper;
    private final AnswerRecordMapper answerRecordMapper;

    public ExamServiceImpl(ExamMapper examMapper, ExamQuestionMapper examQuestionMapper,
                           QuestionMapper questionMapper, ExamAssignmentMapper examAssignmentMapper,
                           ClassInfoMapper classInfoMapper, ClassStudentMapper classStudentMapper,
                           ExamRecordMapper examRecordMapper, AnswerRecordMapper answerRecordMapper) {
        this.examMapper = examMapper;
        this.examQuestionMapper = examQuestionMapper;
        this.questionMapper = questionMapper;
        this.examAssignmentMapper = examAssignmentMapper;
        this.classInfoMapper = classInfoMapper;
        this.classStudentMapper = classStudentMapper;
        this.examRecordMapper = examRecordMapper;
        this.answerRecordMapper = answerRecordMapper;
    }

    @Override
    @Transactional
    public Exam createExam(ExamDTO dto, Long userId) {
        Exam exam = new Exam();
        BeanUtils.copyProperties(dto, exam);
        exam.setCreatedBy(userId);
        examMapper.insert(exam);

        List<ExamQuestion> eqList = new ArrayList<>();
        for (int i = 0; i < dto.getQuestions().size(); i++) {
            ExamDTO.ExamQuestionDTO q = dto.getQuestions().get(i);
            ExamQuestion eq = new ExamQuestion();
            eq.setExamId(exam.getId());
            eq.setQuestionId(q.getQuestionId());
            eq.setScore(q.getScore() != null ? q.getScore() : 5);
            eq.setSortOrder(q.getSortOrder() != null ? q.getSortOrder() : i);
            eqList.add(eq);
        }
        examQuestionMapper.batchInsert(eqList);
        return exam;
    }

    @Override
    @Transactional
    public Exam updateExam(ExamDTO dto, Long userId) {
        Exam existing = examMapper.findById(dto.getId());
        if (existing == null) {
            throw new RuntimeException("试卷不存在");
        }
        if (!existing.getCreatedBy().equals(userId)) {
            throw new RuntimeException("只能修改自己创建的试卷");
        }
        Exam exam = new Exam();
        BeanUtils.copyProperties(dto, exam);
        examMapper.update(exam);

        examQuestionMapper.deleteByExamId(exam.getId());
        List<ExamQuestion> eqList = new ArrayList<>();
        for (int i = 0; i < dto.getQuestions().size(); i++) {
            ExamDTO.ExamQuestionDTO q = dto.getQuestions().get(i);
            ExamQuestion eq = new ExamQuestion();
            eq.setExamId(exam.getId());
            eq.setQuestionId(q.getQuestionId());
            eq.setScore(q.getScore() != null ? q.getScore() : 5);
            eq.setSortOrder(q.getSortOrder() != null ? q.getSortOrder() : i);
            eqList.add(eq);
        }
        if (!eqList.isEmpty()) {
            examQuestionMapper.batchInsert(eqList);
        }
        return exam;
    }

    @Override
    @Transactional
    public void deleteExam(Long id, Long userId) {
        Exam existing = examMapper.findById(id);
        if (existing == null) {
            throw new RuntimeException("试卷不存在");
        }
        if (!existing.getCreatedBy().equals(userId)) {
            throw new RuntimeException("只能删除自己创建的试卷");
        }
        // Clean up exam records and their answers
        List<ExamRecord> records = examRecordMapper.findByExamId(id);
        for (ExamRecord record : records) {
            answerRecordMapper.deleteByRecordId(record.getId());
        }
        examRecordMapper.deleteByExamId(id);
        examAssignmentMapper.deleteByExamId(id);
        examQuestionMapper.deleteByExamId(id);
        examMapper.deleteById(id);
    }

    @Override
    public PageResult<Exam> getExamPage(String subject, String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<Exam> records = examMapper.findByPage(subject, keyword, offset, size);
        long total = examMapper.countByCondition(subject, keyword);
        return PageResult.of(records, total, size, page);
    }

    @Override
    public ExamDetailVO getExamDetail(Long id) {
        Exam exam = examMapper.findById(id);
        if (exam == null) {
            throw new RuntimeException("试卷不存在");
        }
        ExamDetailVO vo = new ExamDetailVO();
        BeanUtils.copyProperties(exam, vo);

        List<ExamQuestion> eqList = examQuestionMapper.findByExamId(id);
        List<QuestionVO> questions = eqList.stream().map(eq -> {
            var q = questionMapper.findById(eq.getQuestionId());
            QuestionVO qvo = new QuestionVO();
            BeanUtils.copyProperties(q, qvo);
            qvo.setScore(eq.getScore());
            return qvo;
        }).collect(Collectors.toList());
        vo.setQuestions(questions);
        return vo;
    }

    @Override
    public ExamTakingVO getExamForTaking(Long id) {
        Exam exam = examMapper.findById(id);
        if (exam == null) {
            throw new RuntimeException("试卷不存在");
        }
        ExamTakingVO vo = new ExamTakingVO();
        BeanUtils.copyProperties(exam, vo);

        List<ExamQuestion> eqList = examQuestionMapper.findByExamId(id);
        List<ExamTakingVO.TakingQuestionVO> questions = eqList.stream().map(eq -> {
            var q = questionMapper.findById(eq.getQuestionId());
            ExamTakingVO.TakingQuestionVO tqvo = new ExamTakingVO.TakingQuestionVO();
            tqvo.setId(q.getId());
            tqvo.setType(q.getType());
            tqvo.setSubject(q.getSubject());
            tqvo.setDifficulty(q.getDifficulty());
            tqvo.setContent(q.getContent());
            tqvo.setOptionsJson(q.getOptionsJson());
            return tqvo;
        }).collect(Collectors.toList());
        vo.setQuestions(questions);
        return vo;
    }

    @Override
    @Transactional
    public void assignToClass(ExamAssignDTO dto, Long teacherId) {
        ClassInfo ci = classInfoMapper.findById(dto.getClassId());
        if (ci == null || !ci.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("无权在此班级发布考试");
        }
        ExamAssignment assignment = new ExamAssignment();
        assignment.setExamId(dto.getExamId());
        assignment.setClassId(dto.getClassId());
        assignment.setDeadline(dto.getDeadline());
        assignment.setAssignedBy(teacherId);
        examAssignmentMapper.insert(assignment);
    }

    @Override
    public void unassignFromClass(Long examId, Long classId, Long teacherId) {
        ClassInfo ci = classInfoMapper.findById(classId);
        if (ci == null || !ci.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("无权操作此班级");
        }
        examAssignmentMapper.deleteByExamAndClass(examId, classId);
    }

    @Override
    public List<ClassVO> getAssignedClasses(Long examId) {
        List<ExamAssignment> assignments = examAssignmentMapper.findByExamId(examId);
        List<ClassVO> result = new ArrayList<>();
        for (ExamAssignment ea : assignments) {
            ClassInfo ci = classInfoMapper.findById(ea.getClassId());
            if (ci != null) {
                ClassVO vo = new ClassVO();
                vo.setId(ci.getId());
                vo.setClassName(ci.getClassName());
                result.add(vo);
            }
        }
        return result;
    }

    @Override
    public List<ExamAssignmentVO> getStudentPendingExams(Long studentId) {
        List<ExamAssignmentVO> result = new ArrayList<>();
        List<ClassStudent> classStudents = classStudentMapper.findByStudentId(studentId);
        Date now = new Date();

        for (ClassStudent cs : classStudents) {
            List<ExamAssignment> assignments = examAssignmentMapper.findByClassId(cs.getClassId());
            for (ExamAssignment assignment : assignments) {
                if (assignment.getDeadline() != null && assignment.getDeadline().before(now)) {
                    continue;
                }

                List<ExamRecord> records = examRecordMapper.findByExamId(assignment.getExamId());
                boolean submitted = records.stream()
                        .anyMatch(r -> r.getUserId().equals(studentId) && "SUBMITTED".equals(r.getStatus()));
                if (submitted) {
                    continue;
                }

                Exam exam = examMapper.findById(assignment.getExamId());
                if (exam == null) continue;
                ClassInfo ci = classInfoMapper.findById(cs.getClassId());

                ExamAssignmentVO vo = new ExamAssignmentVO();
                vo.setAssignmentId(assignment.getId());
                vo.setExamId(exam.getId());
                vo.setExamTitle(exam.getTitle());
                vo.setSubject(exam.getSubject());
                vo.setTotalScore(exam.getTotalScore());
                vo.setDuration(exam.getDuration());
                vo.setClassId(cs.getClassId());
                vo.setClassName(ci != null ? ci.getClassName() : "未知");
                vo.setDeadline(assignment.getDeadline());
                vo.setAssignedTime(assignment.getCreateTime());
                result.add(vo);
            }
        }
        result.sort(Comparator.comparing(ExamAssignmentVO::getDeadline,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return result;
    }
}
