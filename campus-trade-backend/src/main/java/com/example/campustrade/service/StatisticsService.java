package com.example.campustrade.service;

import com.example.campustrade.vo.CategoryStatisticsVO;
import com.example.campustrade.vo.DashboardStatisticsVO;
import com.example.campustrade.vo.OrderStatisticsVO;

import java.util.List;

public interface StatisticsService {

    DashboardStatisticsVO getDashboardStatistics();

    List<CategoryStatisticsVO> listCategoryStatistics();

    List<OrderStatisticsVO> listOrderStatistics();
}
