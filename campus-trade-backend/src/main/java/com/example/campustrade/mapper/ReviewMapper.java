package com.example.campustrade.mapper;

import com.example.campustrade.entity.Review;
import com.example.campustrade.vo.ReviewVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReviewMapper {

    int insert(Review review);

    Review selectById(@Param("id") Integer id);

    Review selectByOrderId(@Param("orderId") Integer orderId);

    List<ReviewVO> selectByProductId(@Param("productId") Integer productId);

    List<ReviewVO> selectBySellerId(@Param("sellerId") Integer sellerId);

    List<ReviewVO> selectListForAdmin();

    int deleteById(@Param("id") Integer id);
}
