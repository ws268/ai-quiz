package com.aiquiz.mapper;

import com.aiquiz.entity.HomeworkQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface HomeworkQuestionMapper {
    int batchInsert(@Param("list") List<HomeworkQuestion> list);
    List<HomeworkQuestion> findByHomeworkId(@Param("homeworkId") Long homeworkId);
    int deleteByHomeworkId(@Param("homeworkId") Long homeworkId);
    int deleteByQuestionId(@Param("questionId") Long questionId);
}
