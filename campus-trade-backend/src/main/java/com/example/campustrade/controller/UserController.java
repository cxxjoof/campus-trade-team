package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.common.TokenUtil;
import com.example.campustrade.common.UserContext;
import com.example.campustrade.dto.PasswordUpdateDTO;
import com.example.campustrade.dto.UserLoginDTO;
import com.example.campustrade.dto.UserRegisterDTO;
import com.example.campustrade.dto.UserUpdateDTO;
import com.example.campustrade.service.UserService;
import com.example.campustrade.vo.LoginVO;
import com.example.campustrade.vo.UserVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody UserRegisterDTO dto) {
        userService.register(dto);
        return Result.success("注册成功", null);
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody UserLoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        userService.logout(TokenUtil.resolveToken(request));
        return Result.success("退出成功", null);
    }

    @GetMapping("/profile")
    public Result<UserVO> profile() {
        return Result.success(userService.getProfile(UserContext.getUserId()));
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody UserUpdateDTO dto) {
        userService.updateProfile(UserContext.getUserId(), dto);
        return Result.success("修改成功", null);
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody PasswordUpdateDTO dto) {
        userService.updatePassword(UserContext.getUserId(), dto);
        return Result.success("密码修改成功", null);
    }
}
