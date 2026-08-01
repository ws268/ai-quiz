package com.aiquiz.mapper;

import com.aiquiz.entity.ClassStudent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ClassStudentMapper {
    int insert(ClassStudent classStudent);
    List<ClassStudent> findByClassId(@Param("classId") Long classId);
    List<ClassStudent> findByStudentId(@Param("studentId") Long studentId);
    int countByClassId(@Param("classId") Long classId);
    int deleteByClassAndStudent(@Param("classId") Long classId, @Param("studentId") Long studentId);
    int deleteByClassId(@Param("classId") Long classId);
}
