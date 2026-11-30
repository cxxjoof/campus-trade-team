-- 答辩演示测试数据（在 init_data 之后执行）

INSERT INTO product (seller_id, category_id, name, description, price, image_url, condition_level, status, view_count)
VALUES (2, 1, '高等数学同济第七版', '大一教材，九成新，无笔记', 15.0, NULL, 'almost_new', 'on_sale', 12) ;;__STMT_END__;;

INSERT INTO product (seller_id, category_id, name, description, price, image_url, condition_level, status, view_count)
VALUES (2, 2, '蓝牙耳机', '降噪耳机，使用半年，功能正常', 89.0, NULL, 'good', 'on_sale', 8) ;;__STMT_END__;;

INSERT INTO product (seller_id, category_id, name, description, price, image_url, condition_level, status, view_count)
VALUES (3, 3, '宿舍台灯', '护眼台灯，三档调光', 25.0, NULL, 'good', 'on_sale', 5) ;;__STMT_END__;;

INSERT INTO product (seller_id, category_id, name, description, price, image_url, condition_level, status, view_count)
VALUES (3, 5, '篮球', '室外篮球，打过几次', 30.0, NULL, 'normal', 'on_sale', 3) ;;__STMT_END__;;

INSERT INTO product (seller_id, category_id, name, description, price, image_url, condition_level, status, view_count)
VALUES (4, 6, '山地自行车', '捷安特山地车，八成新', 350.0, NULL, 'good', 'on_sale', 20) ;;__STMT_END__;;

INSERT INTO product (seller_id, category_id, name, description, price, image_url, condition_level, status, view_count)
VALUES (4, 4, '冬季羽绒服', 'L码，只穿过一个冬天', 120.0, NULL, 'almost_new', 'sold', 15) ;;__STMT_END__;;

-- 已完成订单（商品6已售出）
INSERT INTO order_info (product_id, buyer_id, seller_id, total_amount, status, remark, finish_time)
VALUES (6, 3, 4, 120.0, 'finished', '当面交易', datetime('now', 'localtime', '-7 days')) ;;__STMT_END__;;

INSERT INTO review (order_id, product_id, buyer_id, seller_id, rating, content)
VALUES (1, 6, 3, 4, 5, '衣服很新，卖家态度好') ;;__STMT_END__;;

-- 交易中订单
INSERT INTO order_info (product_id, buyer_id, seller_id, total_amount, status, remark)
VALUES (1, 3, 2, 15.0, 'trading', '希望周末面交') ;;__STMT_END__;;

UPDATE product SET status = 'trading' WHERE id = 1 ;;__STMT_END__;;

-- 收藏
INSERT INTO favorite (user_id, product_id) VALUES (3, 2) ;;__STMT_END__;;
INSERT INTO favorite (user_id, product_id) VALUES (4, 1) ;;__STMT_END__;;

-- 待处理举报
INSERT INTO report (reporter_id, product_id, reported_user_id, reason, description, status)
VALUES (3, 2, 2, '虚假信息', '商品描述与实物不符', 'pending') ;;__STMT_END__;;
