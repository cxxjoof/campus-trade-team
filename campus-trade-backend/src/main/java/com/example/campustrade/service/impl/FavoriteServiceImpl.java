package com.example.campustrade.service.impl;

import com.example.campustrade.common.ResultCode;
import com.example.campustrade.entity.Favorite;
import com.example.campustrade.entity.Product;
import com.example.campustrade.exception.BusinessException;
import com.example.campustrade.mapper.FavoriteMapper;
import com.example.campustrade.mapper.ProductMapper;
import com.example.campustrade.service.FavoriteService;
import com.example.campustrade.vo.FavoriteVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final ProductMapper productMapper;

    public FavoriteServiceImpl(FavoriteMapper favoriteMapper, ProductMapper productMapper) {
        this.favoriteMapper = favoriteMapper;
        this.productMapper = productMapper;
    }

    @Override
    public void addFavorite(Integer userId, Integer productId) {
        if (userId == null || productId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        Product product = requireVisibleProduct(productId);
        if (favoriteMapper.countByUserAndProduct(userId, product.getId()) > 0) {
            throw new BusinessException(ResultCode.FAVORITE_ALREADY_EXISTS);
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(product.getId());
        favoriteMapper.insert(favorite);
    }

    @Override
    public void removeFavorite(Integer userId, Integer productId) {
        if (userId == null || productId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        if (favoriteMapper.deleteByUserAndProduct(userId, productId) != 1) {
            throw new BusinessException(ResultCode.FAVORITE_NOT_FOUND);
        }
    }

    @Override
    public List<FavoriteVO> listMyFavorites(Integer userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return favoriteMapper.selectByUserId(userId);
    }

    @Override
    public boolean hasFavorited(Integer userId, Integer productId) {
        if (userId == null || productId == null) {
            return false;
        }
        return favoriteMapper.countByUserAndProduct(userId, productId) > 0;
    }

    @Override
    public int countByProduct(Integer productId) {
        requireVisibleProduct(productId);
        return favoriteMapper.countByProductId(productId);
    }

    private Product requireVisibleProduct(Integer productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || "deleted".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        return product;
    }
}
