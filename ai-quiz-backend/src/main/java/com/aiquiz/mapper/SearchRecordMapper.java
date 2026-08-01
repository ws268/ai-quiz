package com.aiquiz.mapper;

import com.aiquiz.entity.SearchRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface SearchRecordMapper {
    int insert(SearchRecord record);
    List<SearchRecord> findByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);
    int countByUserId(@Param("userId") Long userId);
    SearchRecord findById(@Param("id") Long id);
}
