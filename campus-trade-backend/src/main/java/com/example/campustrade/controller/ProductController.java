package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.common.UserContext;
import com.example.campustrade.dto.ProductCreateDTO;
import com.example.campustrade.dto.ProductQueryDTO;
import com.example.campustrade.dto.ProductUpdateDTO;
import com.example.campustrade.service.FavoriteService;
import com.example.campustrade.service.ProductService;
import com.example.campustrade.vo.ProductDetailVO;
import com.example.campustrade.vo.ProductVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final FavoriteService favoriteService;

    public ProductController(ProductService productService, FavoriteService favoriteService) {
        this.productService = productService;
        this.favoriteService = favoriteService;
    }

    @PostMapping
    public Result<ProductVO> create(@RequestBody ProductCreateDTO dto) {
        return Result.success(productService.create(UserContext.getUserId(), dto));
    }

    @GetMapping
    public Result<List<ProductVO>> list(@RequestParam(required = false) Integer categoryId) {
        return Result.success(productService.listOnSale(categoryId));
    }

    @GetMapping("/search")
    public Result<List<ProductVO>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice) {
        ProductQueryDTO query = new ProductQueryDTO();
        query.setKeyword(keyword);
        query.setCategoryId(categoryId);
        query.setMinPrice(minPrice);
        query.setMaxPrice(maxPrice);
        return Result.success(productService.search(query));
    }

    @GetMapping("/my")
    public Result<List<ProductVO>> myProducts() {
        return Result.success(productService.listMyProducts(UserContext.getUserId()));
    }

    @GetMapping("/{id}")
    public Result<ProductDetailVO> detail(@PathVariable Integer id) {
        return Result.success(productService.getDetail(id, true));
    }

    @GetMapping("/{id}/favorite-count")
    public Result<Integer> favoriteCount(@PathVariable Integer id) {
        return Result.success(favoriteService.countByProduct(id));
    }

    @PutMapping("/{id}")
    public Result<ProductVO> update(@PathVariable Integer id, @RequestBody ProductUpdateDTO dto) {
        return Result.success(productService.update(UserContext.getUserId(), id, dto));
    }

    @PutMapping("/{id}/off-shelf")
    public Result<Void> offShelf(@PathVariable Integer id) {
        productService.offShelf(UserContext.getUserId(), id);
        return Result.success("下架成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        productService.deleteBySeller(UserContext.getUserId(), id);
        return Result.success("删除成功", null);
    }
}
