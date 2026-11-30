package com.example.campustrade.service.impl;

import com.example.campustrade.common.ResultCode;
import com.example.campustrade.dto.ReportCreateDTO;
import com.example.campustrade.dto.ReportHandleDTO;
import com.example.campustrade.entity.AdminLog;
import com.example.campustrade.entity.Product;
import com.example.campustrade.entity.Report;
import com.example.campustrade.entity.User;
import com.example.campustrade.exception.BusinessException;
import com.example.campustrade.mapper.AdminLogMapper;
import com.example.campustrade.mapper.ProductMapper;
import com.example.campustrade.mapper.ReportMapper;
import com.example.campustrade.mapper.UserMapper;
import com.example.campustrade.service.ReportService;
import com.example.campustrade.vo.ReportVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {

    private final ReportMapper reportMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final AdminLogMapper adminLogMapper;

    public ReportServiceImpl(ReportMapper reportMapper,
                             ProductMapper productMapper,
                             UserMapper userMapper,
                             AdminLogMapper adminLogMapper) {
        this.reportMapper = reportMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
        this.adminLogMapper = adminLogMapper;
    }

    @Override
    public ReportVO create(Integer reporterId, ReportCreateDTO dto) {
        if (reporterId == null || dto == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        if (!StringUtils.hasText(dto.getReason())) {
            throw new BusinessException(ResultCode.REPORT_REASON_EMPTY);
        }
        if (dto.getProductId() == null && dto.getReportedUserId() == null) {
            throw new BusinessException(ResultCode.REPORT_TARGET_EMPTY);
        }

        Integer productId = dto.getProductId();
        Integer reportedUserId = dto.getReportedUserId();
        if (productId != null) {
            Product product = productMapper.selectById(productId);
            if (product == null || "deleted".equals(product.getStatus())) {
                throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
            }
            if (reportedUserId == null) {
                reportedUserId = product.getSellerId();
            }
        }
        if (reportedUserId != null) {
            User user = userMapper.selectById(reportedUserId);
            if (user == null) {
                throw new BusinessException(ResultCode.USER_NOT_FOUND);
            }
        }

        Report report = new Report();
        report.setReporterId(reporterId);
        report.setProductId(productId);
        report.setReportedUserId(reportedUserId);
        report.setReason(dto.getReason().trim());
        report.setDescription(trimToNull(dto.getDescription()));
        report.setStatus("pending");
        reportMapper.insert(report);
        return requireReportDetail(report.getId());
    }

    @Override
    public List<ReportVO> listMyReports(Integer reporterId) {
        if (reporterId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return reportMapper.selectByReporterId(reporterId);
    }

    @Override
    public List<ReportVO> listForAdmin(String status) {
        return reportMapper.selectListForAdmin(trimToNull(status));
    }

    @Override
    public ReportVO getDetailForAdmin(Integer reportId) {
        return requireReportDetail(reportId);
    }

    @Override
    @Transactional
    public void handle(Integer adminId, Integer reportId, ReportHandleDTO dto) {
        Report report = requireReport(reportId);
        if (!"pending".equals(report.getStatus())) {
            throw new BusinessException(ResultCode.REPORT_STATUS_ERROR);
        }
        String handleResult = dto == null ? null : trimToNull(dto.getHandleResult());
        if (!StringUtils.hasText(handleResult)) {
            handleResult = "举报已处理";
        }

        if (reportMapper.updateHandled(reportId, "pending", "processed", handleResult) != 1) {
            throw new BusinessException(ResultCode.REPORT_STATUS_ERROR);
        }

        if (dto != null && Boolean.TRUE.equals(dto.getOffShelfProduct()) && report.getProductId() != null) {
            Product product = productMapper.selectById(report.getProductId());
            if (product != null && "on_sale".equals(product.getStatus())) {
                productMapper.updateStatus(product.getId(), "off_shelf");
            }
        }
        if (dto != null && Boolean.TRUE.equals(dto.getDisableUser()) && report.getReportedUserId() != null) {
            User user = userMapper.selectById(report.getReportedUserId());
            if (user != null && "normal".equals(user.getStatus())) {
                userMapper.updateStatus(user.getId(), "disabled");
            }
        }

        AdminLog adminLog = new AdminLog();
        adminLog.setAdminId(adminId);
        adminLog.setActionType("handle_report");
        adminLog.setTargetType("report");
        adminLog.setTargetId(reportId);
        adminLog.setContent(handleResult);
        adminLogMapper.insert(adminLog);
    }

    @Override
    @Transactional
    public void reject(Integer adminId, Integer reportId) {
        Report report = requireReport(reportId);
        if (!"pending".equals(report.getStatus())) {
            throw new BusinessException(ResultCode.REPORT_STATUS_ERROR);
        }
        if (reportMapper.updateHandled(reportId, "pending", "rejected", "举报已驳回") != 1) {
            throw new BusinessException(ResultCode.REPORT_STATUS_ERROR);
        }

        AdminLog adminLog = new AdminLog();
        adminLog.setAdminId(adminId);
        adminLog.setActionType("reject_report");
        adminLog.setTargetType("report");
        adminLog.setTargetId(reportId);
        adminLog.setContent("驳回举报");
        adminLogMapper.insert(adminLog);
    }

    private Report requireReport(Integer reportId) {
        Report report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new BusinessException(ResultCode.REPORT_NOT_FOUND);
        }
        return report;
    }

    private ReportVO requireReportDetail(Integer reportId) {
        ReportVO report = reportMapper.selectDetailById(reportId);
        if (report == null) {
            throw new BusinessException(ResultCode.REPORT_NOT_FOUND);
        }
        return report;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
