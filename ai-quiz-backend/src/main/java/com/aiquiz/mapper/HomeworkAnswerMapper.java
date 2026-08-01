package com.aiquiz.mapper;

import com.aiquiz.entity.HomeworkAnswer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface HomeworkAnswerMapper {
    int batchInsert(@Param("list") List<HomeworkAnswer> list);
    List<HomeworkAnswer> findByRecordId(@Param("recordId") Long recordId);
    int deleteByRecordId(@Param("recordId") Long recordId);
    int deleteByQuestionId(@Param("questionId") Long questionId);
}
