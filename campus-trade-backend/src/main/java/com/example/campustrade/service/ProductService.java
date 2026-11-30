package com.example.campustrade.service;

import com.example.campustrade.dto.ProductCreateDTO;
import com.example.campustrade.dto.ProductQueryDTO;
import com.example.campustrade.dto.ProductUpdateDTO;
import com.example.campustrade.vo.ProductDetailVO;
import com.example.campustrade.vo.ProductVO;

import java.util.List;

public interface ProductService {

    ProductVO create(Integer sellerId, ProductCreateDTO dto);

    List<ProductVO> listOnSale(Integer categoryId);

    List<ProductVO> search(ProductQueryDTO query);

    ProductDetailVO getDetail(Integer id, boolean incrementView);

    List<ProductVO> listMyProducts(Integer sellerId);

    ProductVO update(Integer sellerId, Integer productId, ProductUpdateDTO dto);

    void offShelf(Integer sellerId, Integer productId);

    void deleteBySeller(Integer sellerId, Integer productId);

    List<ProductVO> listAllForAdmin(String keyword, String status);

    void adminOffShelf(Integer productId);

    void adminRestore(Integer productId);

    void adminDelete(Integer productId);
}
