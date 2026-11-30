package com.example.campustrade.service;

import com.example.campustrade.dto.PasswordUpdateDTO;
import com.example.campustrade.dto.UserLoginDTO;
import com.example.campustrade.dto.UserRegisterDTO;
import com.example.campustrade.dto.UserUpdateDTO;
import com.example.campustrade.vo.LoginVO;
import com.example.campustrade.vo.UserVO;

import java.util.List;

public interface UserService {

    void register(UserRegisterDTO dto);

    LoginVO login(UserLoginDTO dto);

    UserVO getProfile(Integer userId);

    void updateProfile(Integer userId, UserUpdateDTO dto);

    void updatePassword(Integer userId, PasswordUpdateDTO dto);

    void logout(String token);

    List<UserVO> listUsers(String keyword, String status);

    UserVO getUserById(Integer id);

    void disableUser(Integer id);

    void enableUser(Integer id);
}
