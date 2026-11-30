package com.example.campustrade.service.impl;

import com.example.campustrade.common.ResultCode;
import com.example.campustrade.dto.OrderCreateDTO;
import com.example.campustrade.entity.OrderInfo;
import com.example.campustrade.entity.Product;
import com.example.campustrade.exception.BusinessException;
import com.example.campustrade.mapper.OrderMapper;
import com.example.campustrade.mapper.ProductMapper;
import com.example.campustrade.service.OrderService;
import com.example.campustrade.vo.OrderDetailVO;
import com.example.campustrade.vo.OrderVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;

    public OrderServiceImpl(OrderMapper orderMapper, ProductMapper productMapper) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
    }

    @Override
    @Transactional
    public OrderDetailVO createOrder(Integer buyerId, OrderCreateDTO dto) {
        if (buyerId == null || dto == null || dto.getProductId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }

        Product product = requireProduct(dto.getProductId());
        if (product.getSellerId().equals(buyerId)) {
            throw new BusinessException(ResultCode.CANNOT_BUY_OWN_PRODUCT);
        }
        assertPurchasable(product);

        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setProductId(product.getId());
        orderInfo.setBuyerId(buyerId);
        orderInfo.setSellerId(product.getSellerId());
        orderInfo.setTotalAmount(product.getPrice());
        orderInfo.setStatus("trading");
        orderInfo.setRemark(trimToNull(dto.getRemark()));
        orderMapper.insert(orderInfo);

        int updated = productMapper.updateStatusIfCurrent(product.getId(), "on_sale", "trading");
        if (updated != 1) {
            throw new BusinessException(ResultCode.PRODUCT_STATUS_ERROR);
        }
        return requireDetail(orderInfo.getId());
    }

    @Override
    public List<OrderVO> listBuyerOrders(Integer buyerId) {
        return orderMapper.selectByBuyerId(buyerId);
    }

    @Override
    public List<OrderVO> listSellerOrders(Integer sellerId) {
        return orderMapper.selectBySellerId(sellerId);
    }

    @Override
    public OrderDetailVO getOrderDetail(Integer userId, Integer orderId) {
        OrderInfo orderInfo = requireOrder(orderId);
        assertParticipant(userId, orderInfo);
        return requireDetail(orderId);
    }

    @Override
    @Transactional
    public void cancelOrder(Integer userId, Integer orderId) {
        OrderInfo orderInfo = requireOrder(orderId);
        assertParticipant(userId, orderInfo);
        if (!"trading".equals(orderInfo.getStatus()) && !"pending".equals(orderInfo.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        int orderUpdated = orderMapper.updateStatus(orderId, orderInfo.getStatus(), "cancelled", false);
        if (orderUpdated != 1) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        int productUpdated = productMapper.updateStatusIfCurrent(orderInfo.getProductId(), "trading", "on_sale");
        if (productUpdated != 1) {
            throw new BusinessException(ResultCode.PRODUCT_STATUS_ERROR);
        }
    }

    @Override
    @Transactional
    public void finishOrder(Integer userId, Integer orderId) {
        OrderInfo orderInfo = requireOrder(orderId);
        assertParticipant(userId, orderInfo);
        if (!"trading".equals(orderInfo.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        int orderUpdated = orderMapper.updateStatus(orderId, "trading", "finished", true);
        if (orderUpdated != 1) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        int productUpdated = productMapper.updateStatusIfCurrent(orderInfo.getProductId(), "trading", "sold");
        if (productUpdated != 1) {
            throw new BusinessException(ResultCode.PRODUCT_STATUS_ERROR);
        }
    }

    @Override
    public List<OrderVO> listAdminOrders(String status) {
        return orderMapper.selectListForAdmin(trimToNull(status));
    }

    @Override
    public OrderDetailVO getAdminOrderDetail(Integer orderId) {
        requireOrder(orderId);
        return requireDetail(orderId);
    }

    private Product requireProduct(Integer productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || "deleted".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        return product;
    }

    private OrderInfo requireOrder(Integer orderId) {
        OrderInfo orderInfo = orderMapper.selectById(orderId);
        if (orderInfo == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        return orderInfo;
    }

    private OrderDetailVO requireDetail(Integer orderId) {
        OrderDetailVO detail = orderMapper.selectDetailById(orderId);
        if (detail == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        return detail;
    }

    private void assertParticipant(Integer userId, OrderInfo orderInfo) {
        if (userId == null || (!userId.equals(orderInfo.getBuyerId()) && !userId.equals(orderInfo.getSellerId()))) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
    }

    private void assertPurchasable(Product product) {
        String status = product.getStatus();
        if ("on_sale".equals(status)) {
            return;
        }
        if ("off_shelf".equals(status)) {
            throw new BusinessException(ResultCode.PRODUCT_OFF_SHELF);
        }
        if ("sold".equals(status)) {
            throw new BusinessException(ResultCode.PRODUCT_SOLD);
        }
        throw new BusinessException(ResultCode.PRODUCT_STATUS_ERROR);
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
