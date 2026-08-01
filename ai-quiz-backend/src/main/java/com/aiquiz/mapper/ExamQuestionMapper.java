package com.aiquiz.mapper;

import com.aiquiz.entity.ExamQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ExamQuestionMapper {
    int batchInsert(@Param("list") List<ExamQuestion> list);
    List<ExamQuestion> findByExamId(Long examId);
    int deleteByExamId(Long examId);
    int deleteByQuestionId(@Param("questionId") Long questionId);
}
