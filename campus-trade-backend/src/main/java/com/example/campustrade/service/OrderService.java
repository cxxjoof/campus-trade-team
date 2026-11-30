package com.example.campustrade.service;

import com.example.campustrade.dto.OrderCreateDTO;
import com.example.campustrade.vo.OrderDetailVO;
import com.example.campustrade.vo.OrderVO;

import java.util.List;

public interface OrderService {

    OrderDetailVO createOrder(Integer buyerId, OrderCreateDTO dto);

    List<OrderVO> listBuyerOrders(Integer buyerId);

    List<OrderVO> listSellerOrders(Integer sellerId);

    OrderDetailVO getOrderDetail(Integer userId, Integer orderId);

    void cancelOrder(Integer userId, Integer orderId);

    void finishOrder(Integer userId, Integer orderId);

    List<OrderVO> listAdminOrders(String status);

    OrderDetailVO getAdminOrderDetail(Integer orderId);
}
