package com.aiquiz.mapper;

import com.aiquiz.entity.ExamAssignment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ExamAssignmentMapper {
    int insert(ExamAssignment assignment);
    int deleteById(@Param("id") Long id);
    int deleteByExamAndClass(@Param("examId") Long examId, @Param("classId") Long classId);
    List<ExamAssignment> findByExamId(@Param("examId") Long examId);
    List<ExamAssignment> findByClassId(@Param("classId") Long classId);
    int countByExamId(@Param("examId") Long examId);
    int deleteByExamId(@Param("examId") Long examId);
    int deleteByClassId(@Param("classId") Long classId);
}
