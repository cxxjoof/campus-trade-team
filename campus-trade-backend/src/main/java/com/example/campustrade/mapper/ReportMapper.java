package com.example.campustrade.mapper;

import com.example.campustrade.entity.Report;
import com.example.campustrade.vo.ReportVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReportMapper {

    int insert(Report report);

    Report selectById(@Param("id") Integer id);

    ReportVO selectDetailById(@Param("id") Integer id);

    List<ReportVO> selectByReporterId(@Param("reporterId") Integer reporterId);

    List<ReportVO> selectListForAdmin(@Param("status") String status);

    int updateHandled(@Param("id") Integer id,
                      @Param("currentStatus") String currentStatus,
                      @Param("status") String status,
                      @Param("handleResult") String handleResult);
}
