package com.example.campustrade.service.impl;

import com.example.campustrade.mapper.AdminLogMapper;
import com.example.campustrade.service.AdminService;
import com.example.campustrade.vo.AdminLogVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    private final AdminLogMapper adminLogMapper;

    public AdminServiceImpl(AdminLogMapper adminLogMapper) {
        this.adminLogMapper = adminLogMapper;
    }

    @Override
    public List<AdminLogVO> listLogs() {
        return adminLogMapper.selectList();
    }
}
