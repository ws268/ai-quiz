package com.aiquiz.mapper;

import com.aiquiz.entity.AnswerRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface AnswerRecordMapper {
    int batchInsert(@Param("list") List<AnswerRecord> list);
    List<AnswerRecord> findByRecordId(Long recordId);
    int deleteByRecordId(Long recordId);
    int deleteByQuestionId(@Param("questionId") Long questionId);
}
