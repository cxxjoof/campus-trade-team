package com.example.campustrade.service;

import com.example.campustrade.dto.CategoryDTO;
import com.example.campustrade.vo.CategoryStatisticsVO;
import com.example.campustrade.vo.CategoryVO;

import java.util.List;

public interface CategoryService {

    List<CategoryVO> listForVisitor(boolean includeDisabled);

    CategoryVO getById(Integer id, boolean adminView);

    CategoryVO create(CategoryDTO dto);

    CategoryVO update(Integer id, CategoryDTO dto);

    void delete(Integer id);

    void disable(Integer id);

    List<CategoryStatisticsVO> statistics();
}
