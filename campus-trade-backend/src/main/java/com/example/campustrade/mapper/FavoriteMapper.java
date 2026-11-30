package com.example.campustrade.mapper;

import com.example.campustrade.entity.Favorite;
import com.example.campustrade.vo.FavoriteVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FavoriteMapper {

    int insert(Favorite favorite);

    int countByUserAndProduct(@Param("userId") Integer userId, @Param("productId") Integer productId);

    int deleteByUserAndProduct(@Param("userId") Integer userId, @Param("productId") Integer productId);

    int countByProductId(@Param("productId") Integer productId);

    List<FavoriteVO> selectByUserId(@Param("userId") Integer userId);
}
