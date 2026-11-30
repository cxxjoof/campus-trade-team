package com.example.campustrade.service;

import com.example.campustrade.vo.FavoriteVO;

import java.util.List;

public interface FavoriteService {

    void addFavorite(Integer userId, Integer productId);

    void removeFavorite(Integer userId, Integer productId);

    List<FavoriteVO> listMyFavorites(Integer userId);

    boolean hasFavorited(Integer userId, Integer productId);

    int countByProduct(Integer productId);
}
