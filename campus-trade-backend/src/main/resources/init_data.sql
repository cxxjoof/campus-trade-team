-- 初始化基础数据（管理员、分类、测试用户）
-- 密码均为 SHA-256：admin123 / 123456

INSERT INTO user (username, password, student_no, phone, email, role, status)
VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'admin001', NULL, 'admin@campus.edu', 'admin', 'normal') ;;__STMT_END__;;

INSERT INTO user (username, password, student_no, phone, email, role, status)
VALUES ('zhangsan', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '2021001001', '13800000001', 'zhangsan@campus.edu', 'user', 'normal') ;;__STMT_END__;;

INSERT INTO user (username, password, student_no, phone, email, role, status)
VALUES ('lisi', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '2021001002', '13800000002', 'lisi@campus.edu', 'user', 'normal') ;;__STMT_END__;;

INSERT INTO user (username, password, student_no, phone, email, role, status)
VALUES ('wangwu', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '2021001003', '13800000003', 'wangwu@campus.edu', 'user', 'normal') ;;__STMT_END__;;

INSERT INTO category (name, description) VALUES ('教材书籍', '课程教材、考研资料、课外书籍等') ;;__STMT_END__;;
INSERT INTO category (name, description) VALUES ('电子产品', '手机、耳机、键盘、鼠标、平板等') ;;__STMT_END__;;
INSERT INTO category (name, description) VALUES ('生活用品', '宿舍用品、收纳用品、台灯等') ;;__STMT_END__;;
INSERT INTO category (name, description) VALUES ('服装饰品', '衣服、鞋子、包、饰品等') ;;__STMT_END__;;
INSERT INTO category (name, description) VALUES ('运动器材', '球拍、篮球、瑜伽垫等') ;;__STMT_END__;;
INSERT INTO category (name, description) VALUES ('交通工具', '自行车、电动车、滑板等') ;;__STMT_END__;;
INSERT INTO category (name, description) VALUES ('其他物品', '其他二手闲置物品') ;;__STMT_END__;;
