package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.service.AdminService;
import com.example.campustrade.vo.AdminLogVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/logs")
    public Result<List<AdminLogVO>> listLogs() {
        return Result.success(adminService.listLogs());
    }
}
