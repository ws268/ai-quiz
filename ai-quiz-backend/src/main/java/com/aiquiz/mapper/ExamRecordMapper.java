package com.aiquiz.mapper;

import com.aiquiz.entity.ExamRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ExamRecordMapper {
    ExamRecord findById(Long id);
    int insert(ExamRecord record);
    int update(ExamRecord record);
    List<ExamRecord> findByUserId(@Param("userId") Long userId,
                                  @Param("offset") int offset,
                                  @Param("limit") int limit);
    long countByUserId(Long userId);
    List<ExamRecord> findByExamId(Long examId);
    long countByExamId(Long examId);
    long countAll();
    int deleteById(@Param("id") Long id);
    int deleteByExamId(@Param("examId") Long examId);
}
