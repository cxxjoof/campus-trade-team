package com.example.campustrade.mapper;

import com.example.campustrade.entity.AdminLog;
import com.example.campustrade.vo.AdminLogVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AdminLogMapper {

    @Insert("INSERT INTO admin_log (admin_id, action_type, target_type, target_id, content) " +
            "VALUES (#{adminId}, #{actionType}, #{targetType}, #{targetId}, #{content})")
    int insert(AdminLog adminLog);

    @Select("SELECT l.id AS id, " +
            "l.admin_id AS adminId, " +
            "u.username AS adminName, " +
            "CASE l.action_type " +
            "WHEN 'disable' THEN '禁用' " +
            "WHEN 'enable' THEN '启用' " +
            "WHEN 'off_shelf' THEN '下架' " +
            "WHEN 'restore' THEN '恢复' " +
            "WHEN 'delete' THEN '删除' " +
            "WHEN 'handle_report' THEN '处理举报' " +
            "WHEN 'reject_report' THEN '驳回举报' " +
            "ELSE l.action_type END AS action, " +
            "CASE l.target_type " +
            "WHEN 'user' THEN '用户' " +
            "WHEN 'product' THEN '商品' " +
            "WHEN 'report' THEN '举报' " +
            "WHEN 'review' THEN '评价' " +
            "WHEN 'category' THEN '分类' " +
            "WHEN 'order' THEN '订单' " +
            "ELSE l.target_type END AS targetType, " +
            "l.target_id AS targetId, " +
            "l.content AS detail, " +
            "l.create_time AS createdAt " +
            "FROM admin_log l " +
            "LEFT JOIN user u ON l.admin_id = u.id " +
            "ORDER BY l.create_time DESC, l.id DESC")
    List<AdminLogVO> selectList();
}
