package com.aiquiz.mapper;

import com.aiquiz.entity.Exam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ExamMapper {
    Exam findById(Long id);
    int insert(Exam exam);
    int update(Exam exam);
    int deleteById(Long id);
    List<Exam> findByPage(@Param("subject") String subject,
                          @Param("keyword") String keyword,
                          @Param("offset") int offset,
                          @Param("limit") int limit);
    long countByCondition(@Param("subject") String subject,
                          @Param("keyword") String keyword);
    long countAll();
}
