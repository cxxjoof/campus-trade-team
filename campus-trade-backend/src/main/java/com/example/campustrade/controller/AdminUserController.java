package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.service.UserService;
import com.example.campustrade.vo.UserVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public Result<List<UserVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return Result.success(userService.listUsers(keyword, status));
    }

    @GetMapping("/{id}")
    public Result<UserVO> detail(@PathVariable Integer id) {
        return Result.success(userService.getUserById(id));
    }

    @PutMapping("/{id}/disable")
    public Result<Void> disable(@PathVariable Integer id) {
        userService.disableUser(id);
        return Result.success("用户已禁用", null);
    }

    @PutMapping("/{id}/enable")
    public Result<Void> enable(@PathVariable Integer id) {
        userService.enableUser(id);
        return Result.success("用户已恢复", null);
    }
}
