package com.example.campustrade.mapper;

import com.example.campustrade.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    int insert(User user);

    User selectById(@Param("id") Integer id);

    User selectByUsername(@Param("username") String username);

    User selectByStudentNo(@Param("studentNo") String studentNo);

    User selectByPhone(@Param("phone") String phone);

    User selectByEmail(@Param("email") String email);

    int updateProfile(User user);

    int updatePassword(@Param("id") Integer id, @Param("password") String password);

    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    List<User> selectList(@Param("keyword") String keyword, @Param("status") String status);
}
