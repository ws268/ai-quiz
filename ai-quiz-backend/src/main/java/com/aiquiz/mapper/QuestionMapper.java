package com.aiquiz.mapper;

import com.aiquiz.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface QuestionMapper {
    Question findById(Long id);
    int insert(Question question);
    int update(Question question);
    int deleteById(Long id);
    List<Question> findByPage(@Param("type") String type,
                              @Param("subject") String subject,
                              @Param("difficulty") Integer difficulty,
                              @Param("keyword") String keyword,
                              @Param("offset") int offset,
                              @Param("limit") int limit);
    long countByCondition(@Param("type") String type,
                          @Param("subject") String subject,
                          @Param("difficulty") Integer difficulty,
                          @Param("keyword") String keyword);
    long countAll();
    List<Question> findRandomByCondition(@Param("subject") String subject,
                                         @Param("type") String type,
                                         @Param("difficulty") Integer difficulty,
                                         @Param("limit") int limit);
}
