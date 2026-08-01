package com.aiquiz.mapper;

import com.aiquiz.entity.HomeworkRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface HomeworkRecordMapper {
    int insert(HomeworkRecord record);
    int update(HomeworkRecord record);
    HomeworkRecord findById(@Param("id") Long id);
    HomeworkRecord findByHomeworkAndStudent(@Param("homeworkId") Long homeworkId, @Param("studentId") Long studentId);
    List<HomeworkRecord> findByHomeworkId(@Param("homeworkId") Long homeworkId);
    List<HomeworkRecord> findByStudentId(@Param("studentId") Long studentId, @Param("offset") int offset, @Param("limit") int limit);
    int countByStudentId(@Param("studentId") Long studentId);
    int deleteById(@Param("id") Long id);
    int deleteByHomeworkId(@Param("homeworkId") Long homeworkId);
}
