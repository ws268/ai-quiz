package com.aiquiz.mapper;

import com.aiquiz.entity.ClassInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ClassInfoMapper {
    int insert(ClassInfo classInfo);
    ClassInfo findById(@Param("id") Long id);
    ClassInfo findByInviteCode(@Param("inviteCode") String inviteCode);
    List<ClassInfo> findByTeacherId(@Param("teacherId") Long teacherId);
    int deleteById(@Param("id") Long id);
}
