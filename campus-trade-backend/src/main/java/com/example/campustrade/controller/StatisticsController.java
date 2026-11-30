package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.service.StatisticsService;
import com.example.campustrade.vo.CategoryStatisticsVO;
import com.example.campustrade.vo.DashboardStatisticsVO;
import com.example.campustrade.vo.OrderStatisticsVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/dashboard")
    public Result<DashboardStatisticsVO> dashboard() {
        return Result.success(statisticsService.getDashboardStatistics());
    }

    @GetMapping("/categories")
    public Result<List<CategoryStatisticsVO>> categories() {
        return Result.success(statisticsService.listCategoryStatistics());
    }

    @GetMapping("/orders")
    public Result<List<OrderStatisticsVO>> orders() {
        return Result.success(statisticsService.listOrderStatistics());
    }
}
