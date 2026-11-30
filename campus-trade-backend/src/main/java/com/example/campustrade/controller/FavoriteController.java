package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.common.UserContext;
import com.example.campustrade.service.FavoriteService;
import com.example.campustrade.vo.FavoriteVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/{productId}")
    public Result<Void> add(@PathVariable Integer productId) {
        favoriteService.addFavorite(UserContext.getUserId(), productId);
        return Result.success("收藏成功", null);
    }

    @DeleteMapping("/{productId}")
    public Result<Void> remove(@PathVariable Integer productId) {
        favoriteService.removeFavorite(UserContext.getUserId(), productId);
        return Result.success("取消收藏成功", null);
    }

    @GetMapping("/my")
    public Result<List<FavoriteVO>> myFavorites() {
        return Result.success(favoriteService.listMyFavorites(UserContext.getUserId()));
    }

    @GetMapping("/check/{productId}")
    public Result<Boolean> check(@PathVariable Integer productId) {
        return Result.success(favoriteService.hasFavorited(UserContext.getUserId(), productId));
    }
}
