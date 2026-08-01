package com.aiquiz.mapper;

import com.aiquiz.entity.KnowledgePoint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface KnowledgePointMapper {
    int upsert(KnowledgePoint point);
    List<KnowledgePoint> findByStudentId(@Param("studentId") Long studentId);
    KnowledgePoint findByStudentAndPoint(@Param("studentId") Long studentId, @Param("pointName") String pointName);
}
