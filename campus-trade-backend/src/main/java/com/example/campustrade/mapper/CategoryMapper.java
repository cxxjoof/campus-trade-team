package com.example.campustrade.mapper;

import com.example.campustrade.entity.Category;
import com.example.campustrade.vo.CategoryStatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CategoryMapper {

    int insert(Category category);

    int update(Category category);

    int deleteById(@Param("id") Integer id);

    Category selectById(@Param("id") Integer id);

    Category selectByName(@Param("name") String name);

    List<Category> selectByStatus(@Param("status") String status);

    List<Category> selectAll();

    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    int countProductsByCategoryId(@Param("categoryId") Integer categoryId);

    List<CategoryStatisticsVO> selectStatistics();
}
