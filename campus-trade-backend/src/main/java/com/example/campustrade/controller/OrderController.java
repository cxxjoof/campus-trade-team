package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.common.UserContext;
import com.example.campustrade.dto.OrderCreateDTO;
import com.example.campustrade.service.OrderService;
import com.example.campustrade.vo.OrderDetailVO;
import com.example.campustrade.vo.OrderVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public Result<OrderDetailVO> create(@RequestBody OrderCreateDTO dto) {
        return Result.success(orderService.createOrder(UserContext.getUserId(), dto));
    }

    @GetMapping("/buyer")
    public Result<List<OrderVO>> buyerOrders() {
        return Result.success(orderService.listBuyerOrders(UserContext.getUserId()));
    }

    @GetMapping("/seller")
    public Result<List<OrderVO>> sellerOrders() {
        return Result.success(orderService.listSellerOrders(UserContext.getUserId()));
    }

    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Integer id) {
        return Result.success(orderService.getOrderDetail(UserContext.getUserId(), id));
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Integer id) {
        orderService.cancelOrder(UserContext.getUserId(), id);
        return Result.success("订单已取消", null);
    }

    @PutMapping("/{id}/finish")
    public Result<Void> finish(@PathVariable Integer id) {
        orderService.finishOrder(UserContext.getUserId(), id);
        return Result.success("订单已完成", null);
    }
}
