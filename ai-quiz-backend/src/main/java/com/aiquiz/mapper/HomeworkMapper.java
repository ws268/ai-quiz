package com.aiquiz.mapper;

import com.aiquiz.entity.Homework;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface HomeworkMapper {
    int insert(Homework homework);
    int update(Homework homework);
    Homework findById(@Param("id") Long id);
    List<Homework> findByClassId(@Param("classId") Long classId, @Param("offset") int offset, @Param("limit") int limit);
    List<Homework> findAllByClassId(@Param("classId") Long classId);
    int countByClassId(@Param("classId") Long classId);
    int deleteById(@Param("id") Long id);
    int deleteByClassId(@Param("classId") Long classId);
}
