package com.example.campustrade.mapper;

import com.example.campustrade.entity.OrderInfo;
import com.example.campustrade.vo.OrderDetailVO;
import com.example.campustrade.vo.OrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderMapper {

    int insert(OrderInfo orderInfo);

    OrderInfo selectById(@Param("id") Integer id);

    OrderDetailVO selectDetailById(@Param("id") Integer id);

    List<OrderVO> selectByBuyerId(@Param("buyerId") Integer buyerId);

    List<OrderVO> selectBySellerId(@Param("sellerId") Integer sellerId);

    List<OrderVO> selectListForAdmin(@Param("status") String status);

    int updateStatus(@Param("id") Integer id,
                     @Param("currentStatus") String currentStatus,
                     @Param("status") String status,
                     @Param("setFinishTime") boolean setFinishTime);
}
