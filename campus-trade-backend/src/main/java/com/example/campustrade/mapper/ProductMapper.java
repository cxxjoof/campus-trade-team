package com.example.campustrade.mapper;

import com.example.campustrade.dto.ProductQueryDTO;
import com.example.campustrade.entity.Product;
import com.example.campustrade.vo.ProductDetailVO;
import com.example.campustrade.vo.ProductVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductMapper {

    int insert(Product product);

    int update(Product product);

    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    int updateStatusIfCurrent(@Param("id") Integer id,
                              @Param("currentStatus") String currentStatus,
                              @Param("status") String status);

    int incrementViewCount(@Param("id") Integer id);

    Product selectById(@Param("id") Integer id);

    ProductDetailVO selectDetailById(@Param("id") Integer id);

    List<ProductVO> selectList(ProductQueryDTO query);

    List<ProductVO> selectBySellerId(@Param("sellerId") Integer sellerId);
}
