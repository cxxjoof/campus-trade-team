package com.example.campustrade.service;

import com.example.campustrade.dto.ReportCreateDTO;
import com.example.campustrade.dto.ReportHandleDTO;
import com.example.campustrade.vo.ReportVO;

import java.util.List;

public interface ReportService {

    ReportVO create(Integer reporterId, ReportCreateDTO dto);

    List<ReportVO> listMyReports(Integer reporterId);

    List<ReportVO> listForAdmin(String status);

    ReportVO getDetailForAdmin(Integer reportId);

    void handle(Integer adminId, Integer reportId, ReportHandleDTO dto);

    void reject(Integer adminId, Integer reportId);
}
