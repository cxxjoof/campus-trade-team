package com.example.campustrade.controller;

import com.example.campustrade.common.Result;
import com.example.campustrade.service.OrderService;
import com.example.campustrade.vo.OrderDetailVO;
import com.example.campustrade.vo.OrderVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public Result<List<OrderVO>> list(@RequestParam(required = false) String status) {
        return Result.success(orderService.listAdminOrders(status));
    }

    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Integer id) {
        return Result.success(orderService.getAdminOrderDetail(id));
    }
}
