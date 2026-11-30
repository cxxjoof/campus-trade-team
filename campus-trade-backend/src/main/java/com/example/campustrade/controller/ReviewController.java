package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.common.UserContext;
import com.example.campustrade.dto.ReviewCreateDTO;
import com.example.campustrade.service.ReviewService;
import com.example.campustrade.vo.ReviewCheckVO;
import com.example.campustrade.vo.ReviewVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public Result<ReviewVO> create(@RequestBody ReviewCreateDTO dto) {
        return Result.success(reviewService.create(UserContext.getUserId(), dto));
    }

    @GetMapping("/product/{productId}")
    public Result<List<ReviewVO>> productReviews(@PathVariable Integer productId) {
        return Result.success(reviewService.listByProduct(productId));
    }

    @GetMapping("/seller/{sellerId}")
    public Result<List<ReviewVO>> sellerReviews(@PathVariable Integer sellerId) {
        return Result.success(reviewService.listBySeller(sellerId));
    }

    @GetMapping("/order/{orderId}/check")
    public Result<ReviewCheckVO> check(@PathVariable Integer orderId) {
        return Result.success(reviewService.checkByOrder(UserContext.getUserId(), orderId));
    }
}
