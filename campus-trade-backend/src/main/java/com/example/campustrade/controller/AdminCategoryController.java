package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.dto.CategoryDTO;
import com.example.campustrade.service.CategoryService;
import com.example.campustrade.vo.CategoryStatisticsVO;
import com.example.campustrade.vo.CategoryVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public Result<CategoryVO> create(@RequestBody CategoryDTO dto) {
        return Result.success(categoryService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<CategoryVO> update(@PathVariable Integer id, @RequestBody CategoryDTO dto) {
        return Result.success(categoryService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        categoryService.delete(id);
        return Result.success("删除成功", null);
    }

    @PutMapping("/{id}/disable")
    public Result<Void> disable(@PathVariable Integer id) {
        categoryService.disable(id);
        return Result.success("分类已禁用", null);
    }

    @GetMapping("/statistics")
    public Result<List<CategoryStatisticsVO>> statistics() {
        return Result.success(categoryService.statistics());
    }
}
