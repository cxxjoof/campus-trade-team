package com.example.campustrade.mapper;

import com.example.campustrade.vo.DashboardStatisticsVO;
import com.example.campustrade.vo.OrderStatisticsVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface StatisticsMapper {

    DashboardStatisticsVO selectDashboardStatistics();

    List<OrderStatisticsVO> selectOrderStatistics();
}
