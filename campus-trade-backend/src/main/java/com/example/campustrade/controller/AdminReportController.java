package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.common.UserContext;
import com.example.campustrade.dto.ReportHandleDTO;
import com.example.campustrade.service.ReportService;
import com.example.campustrade.vo.ReportVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    private final ReportService reportService;

    public AdminReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public Result<List<ReportVO>> list(@RequestParam(required = false) String status) {
        return Result.success(reportService.listForAdmin(status));
    }

    @GetMapping("/{id}")
    public Result<ReportVO> detail(@PathVariable Integer id) {
        return Result.success(reportService.getDetailForAdmin(id));
    }

    @PutMapping("/{id}/handle")
    public Result<Void> handle(@PathVariable Integer id, @RequestBody(required = false) ReportHandleDTO dto) {
        reportService.handle(UserContext.getUserId(), id, dto);
        return Result.success("举报已处理", null);
    }

    @PutMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Integer id) {
        reportService.reject(UserContext.getUserId(), id);
        return Result.success("举报已驳回", null);
    }
}
