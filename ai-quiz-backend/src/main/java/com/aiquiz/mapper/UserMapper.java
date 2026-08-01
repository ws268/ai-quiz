package com.aiquiz.mapper;

import com.aiquiz.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface UserMapper {
    User findById(Long id);
    User findByUsername(String username);
    int insert(User user);
    int update(User user);
    List<User> findAll(@Param("keyword") String keyword);
    List<User> findByPage(@Param("keyword") String keyword,
                          @Param("offset") int offset,
                          @Param("limit") int limit);
    long countByCondition(@Param("keyword") String keyword);
    long countAll();
    int deleteById(Long id);
}
