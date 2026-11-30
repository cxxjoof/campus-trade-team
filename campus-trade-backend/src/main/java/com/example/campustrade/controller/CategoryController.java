package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.common.UserContext;
import com.example.campustrade.service.CategoryService;
import com.example.campustrade.vo.CategoryVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public Result<List<CategoryVO>> list() {
        boolean includeDisabled = UserContext.isAdmin();
        return Result.success(categoryService.listForVisitor(includeDisabled));
    }

    @GetMapping("/{id}")
    public Result<CategoryVO> detail(@PathVariable Integer id) {
        return Result.success(categoryService.getById(id, UserContext.isAdmin()));
    }
}
