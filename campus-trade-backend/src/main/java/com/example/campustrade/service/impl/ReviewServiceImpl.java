package com.example.campustrade.service.impl;

import com.example.campustrade.common.ResultCode;
import com.example.campustrade.dto.ReviewCreateDTO;
import com.example.campustrade.entity.AdminLog;
import com.example.campustrade.entity.OrderInfo;
import com.example.campustrade.entity.Review;
import com.example.campustrade.exception.BusinessException;
import com.example.campustrade.mapper.AdminLogMapper;
import com.example.campustrade.mapper.OrderMapper;
import com.example.campustrade.mapper.ReviewMapper;
import com.example.campustrade.service.ReviewService;
import com.example.campustrade.vo.ReviewCheckVO;
import com.example.campustrade.vo.ReviewVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final AdminLogMapper adminLogMapper;

    public ReviewServiceImpl(ReviewMapper reviewMapper, OrderMapper orderMapper, AdminLogMapper adminLogMapper) {
        this.reviewMapper = reviewMapper;
        this.orderMapper = orderMapper;
        this.adminLogMapper = adminLogMapper;
    }

    @Override
    public ReviewVO create(Integer buyerId, ReviewCreateDTO dto) {
        if (buyerId == null || dto == null || dto.getOrderId() == null || dto.getRating() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        if (dto.getRating() < 1 || dto.getRating() > 5) {
            throw new BusinessException(ResultCode.REVIEW_RATING_ERROR);
        }

        OrderInfo orderInfo = requireOrder(dto.getOrderId());
        if (!buyerId.equals(orderInfo.getBuyerId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (!"finished".equals(orderInfo.getStatus())) {
            throw new BusinessException(ResultCode.REVIEW_ORDER_NOT_FINISHED);
        }
        if (reviewMapper.selectByOrderId(orderInfo.getId()) != null) {
            throw new BusinessException(ResultCode.REVIEW_ALREADY_EXISTS);
        }

        Review review = new Review();
        review.setOrderId(orderInfo.getId());
        review.setProductId(orderInfo.getProductId());
        review.setBuyerId(orderInfo.getBuyerId());
        review.setSellerId(orderInfo.getSellerId());
        review.setRating(dto.getRating());
        review.setContent(trimToNull(dto.getContent()));
        reviewMapper.insert(review);
        return requireReviewVo(review.getId());
    }

    @Override
    public List<ReviewVO> listByProduct(Integer productId) {
        if (productId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        return reviewMapper.selectByProductId(productId);
    }

    @Override
    public List<ReviewVO> listBySeller(Integer sellerId) {
        if (sellerId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        return reviewMapper.selectBySellerId(sellerId);
    }

    @Override
    public ReviewCheckVO checkByOrder(Integer userId, Integer orderId) {
        OrderInfo orderInfo = requireOrder(orderId);
        if (userId == null || (!userId.equals(orderInfo.getBuyerId()) && !userId.equals(orderInfo.getSellerId()))) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        Review review = reviewMapper.selectByOrderId(orderId);
        ReviewCheckVO result = new ReviewCheckVO();
        result.setReviewed(review != null);
        result.setReviewId(review == null ? null : review.getId());
        return result;
    }

    @Override
    public List<ReviewVO> listForAdmin() {
        return reviewMapper.selectListForAdmin();
    }

    @Override
    public void deleteByAdmin(Integer adminId, Integer reviewId) {
        ReviewVO review = requireReviewVo(reviewId);
        if (reviewMapper.deleteById(reviewId) != 1) {
            throw new BusinessException(ResultCode.REVIEW_NOT_FOUND);
        }

        AdminLog adminLog = new AdminLog();
        adminLog.setAdminId(adminId);
        adminLog.setActionType("delete");
        adminLog.setTargetType("review");
        adminLog.setTargetId(reviewId);
        adminLog.setContent("删除评价，订单ID：" + review.getOrderId());
        adminLogMapper.insert(adminLog);
    }

    private OrderInfo requireOrder(Integer orderId) {
        OrderInfo orderInfo = orderMapper.selectById(orderId);
        if (orderInfo == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        return orderInfo;
    }

    private ReviewVO requireReviewVo(Integer reviewId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException(ResultCode.REVIEW_NOT_FOUND);
        }
        List<ReviewVO> list = reviewMapper.selectListForAdmin();
        for (ReviewVO item : list) {
            if (reviewId.equals(item.getId())) {
                return item;
            }
        }
        throw new BusinessException(ResultCode.REVIEW_NOT_FOUND);
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
