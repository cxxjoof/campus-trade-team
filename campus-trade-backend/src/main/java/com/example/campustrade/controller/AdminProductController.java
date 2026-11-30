package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.service.ProductService;
import com.example.campustrade.vo.ProductVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public Result<List<ProductVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return Result.success(productService.listAllForAdmin(keyword, status));
    }

    @PutMapping("/{id}/off-shelf")
    public Result<Void> offShelf(@PathVariable Integer id) {
        productService.adminOffShelf(id);
        return Result.success("商品已下架", null);
    }

    @PutMapping("/{id}/restore")
    public Result<Void> restore(@PathVariable Integer id) {
        productService.adminRestore(id);
        return Result.success("商品已恢复上架", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        productService.adminDelete(id);
        return Result.success("商品已删除", null);
    }
}
