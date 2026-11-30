package com.example.campustrade.service;

import com.example.campustrade.dto.ReviewCreateDTO;
import com.example.campustrade.vo.ReviewCheckVO;
import com.example.campustrade.vo.ReviewVO;

import java.util.List;

public interface ReviewService {

    ReviewVO create(Integer buyerId, ReviewCreateDTO dto);

    List<ReviewVO> listByProduct(Integer productId);

    List<ReviewVO> listBySeller(Integer sellerId);

    ReviewCheckVO checkByOrder(Integer userId, Integer orderId);

    List<ReviewVO> listForAdmin();

    void deleteByAdmin(Integer adminId, Integer reviewId);
}
