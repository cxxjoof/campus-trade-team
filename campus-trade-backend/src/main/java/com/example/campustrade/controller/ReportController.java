package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.common.UserContext;
import com.example.campustrade.dto.ReportCreateDTO;
import com.example.campustrade.service.ReportService;
import com.example.campustrade.vo.ReportVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public Result<ReportVO> create(@RequestBody ReportCreateDTO dto) {
        return Result.success(reportService.create(UserContext.getUserId(), dto));
    }

    @GetMapping("/my")
    public Result<List<ReportVO>> myReports() {
        return Result.success(reportService.listMyReports(UserContext.getUserId()));
    }
}
