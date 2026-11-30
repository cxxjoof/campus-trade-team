package com.example.campustrade.service.impl;

import com.example.campustrade.mapper.CategoryMapper;
import com.example.campustrade.mapper.StatisticsMapper;
import com.example.campustrade.service.StatisticsService;
import com.example.campustrade.vo.CategoryStatisticsVO;
import com.example.campustrade.vo.DashboardStatisticsVO;
import com.example.campustrade.vo.OrderStatisticsVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    private final StatisticsMapper statisticsMapper;
    private final CategoryMapper categoryMapper;

    public StatisticsServiceImpl(StatisticsMapper statisticsMapper, CategoryMapper categoryMapper) {
        this.statisticsMapper = statisticsMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public DashboardStatisticsVO getDashboardStatistics() {
        return statisticsMapper.selectDashboardStatistics();
    }

    @Override
    public List<CategoryStatisticsVO> listCategoryStatistics() {
        return categoryMapper.selectStatistics();
    }

    @Override
    public List<OrderStatisticsVO> listOrderStatistics() {
        return statisticsMapper.selectOrderStatistics();
    }
}
