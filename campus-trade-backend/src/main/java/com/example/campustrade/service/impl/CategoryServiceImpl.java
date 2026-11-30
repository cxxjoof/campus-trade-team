package com.example.campustrade.service.impl;

import com.example.campustrade.common.ResultCode;
import com.example.campustrade.dto.CategoryDTO;
import com.example.campustrade.entity.Category;
import com.example.campustrade.exception.BusinessException;
import com.example.campustrade.mapper.CategoryMapper;
import com.example.campustrade.service.CategoryService;
import com.example.campustrade.vo.CategoryStatisticsVO;
import com.example.campustrade.vo.CategoryVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<CategoryVO> listForVisitor(boolean includeDisabled) {
        List<Category> categories = includeDisabled
                ? categoryMapper.selectAll()
                : categoryMapper.selectByStatus("enabled");
        List<CategoryVO> list = new ArrayList<>();
        for (Category category : categories) {
            list.add(CategoryVO.from(category));
        }
        return list;
    }

    @Override
    public CategoryVO getById(Integer id, boolean adminView) {
        Category category = requireCategory(id);
        if (!adminView && !"enabled".equals(category.getStatus())) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        return CategoryVO.from(category);
    }

    @Override
    public CategoryVO create(CategoryDTO dto) {
        validateName(dto);
        if (categoryMapper.selectByName(dto.getName().trim()) != null) {
            throw new BusinessException(ResultCode.CATEGORY_NAME_EXISTS);
        }
        Category category = new Category();
        category.setName(dto.getName().trim());
        category.setDescription(emptyToNull(dto.getDescription()));
        category.setStatus("enabled");
        categoryMapper.insert(category);
        return CategoryVO.from(requireCategory(category.getId()));
    }

    @Override
    public CategoryVO update(Integer id, CategoryDTO dto) {
        Category category = requireCategory(id);
        validateName(dto);
        String name = dto.getName().trim();
        Category byName = categoryMapper.selectByName(name);
        if (byName != null && !byName.getId().equals(id)) {
            throw new BusinessException(ResultCode.CATEGORY_NAME_EXISTS);
        }
        category.setName(name);
        category.setDescription(emptyToNull(dto.getDescription()));
        categoryMapper.update(category);
        return CategoryVO.from(requireCategory(id));
    }

    @Override
    public void delete(Integer id) {
        requireCategory(id);
        int productCount = categoryMapper.countProductsByCategoryId(id);
        if (productCount > 0) {
            throw new BusinessException(ResultCode.CATEGORY_HAS_PRODUCTS);
        }
        categoryMapper.deleteById(id);
    }

    @Override
    public void disable(Integer id) {
        requireCategory(id);
        categoryMapper.updateStatus(id, "disabled");
    }

    @Override
    public List<CategoryStatisticsVO> statistics() {
        return categoryMapper.selectStatistics();
    }

    private Category requireCategory(Integer id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        return category;
    }

    private void validateName(CategoryDTO dto) {
        if (dto == null || !StringUtils.hasText(dto.getName())) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
    }

    private String emptyToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
