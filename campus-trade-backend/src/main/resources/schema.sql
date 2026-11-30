-- 校园二手交易平台管理系统 - 建表脚本
-- 语句分隔符见 DataInitializer.STMT_SEP

PRAGMA foreign_keys = ON ;;__STMT_END__;;

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL,
    student_no TEXT UNIQUE,
    phone TEXT UNIQUE,
    email TEXT UNIQUE,
    avatar TEXT,
    role TEXT NOT NULL DEFAULT 'user' CHECK(role IN ('user', 'admin')),
    status TEXT NOT NULL DEFAULT 'normal' CHECK(status IN ('normal', 'disabled')),
    create_time TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    update_time TEXT
) ;;__STMT_END__;;

-- 商品分类表
CREATE TABLE IF NOT EXISTS category (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE,
    description TEXT,
    status TEXT NOT NULL DEFAULT 'enabled' CHECK(status IN ('enabled', 'disabled')),
    create_time TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    update_time TEXT
) ;;__STMT_END__;;

-- 商品表
CREATE TABLE IF NOT EXISTS product (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    seller_id INTEGER NOT NULL,
    category_id INTEGER NOT NULL,
    name TEXT NOT NULL,
    description TEXT,
    price REAL NOT NULL CHECK(price >= 0),
    image_url TEXT,
    condition_level TEXT NOT NULL CHECK(condition_level IN ('new', 'almost_new', 'good', 'normal', 'old')),
    status TEXT NOT NULL DEFAULT 'on_sale' CHECK(status IN ('on_sale', 'trading', 'sold', 'off_shelf', 'deleted')),
    view_count INTEGER NOT NULL DEFAULT 0,
    create_time TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    update_time TEXT,
    FOREIGN KEY (seller_id) REFERENCES user(id),
    FOREIGN KEY (category_id) REFERENCES category(id)
) ;;__STMT_END__;;

-- 订单表
CREATE TABLE IF NOT EXISTS order_info (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    product_id INTEGER NOT NULL,
    buyer_id INTEGER NOT NULL,
    seller_id INTEGER NOT NULL,
    total_amount REAL NOT NULL CHECK(total_amount >= 0),
    status TEXT NOT NULL DEFAULT 'pending' CHECK(status IN ('pending', 'trading', 'finished', 'cancelled')),
    remark TEXT,
    create_time TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    finish_time TEXT,
    update_time TEXT,
    FOREIGN KEY (product_id) REFERENCES product(id),
    FOREIGN KEY (buyer_id) REFERENCES user(id),
    FOREIGN KEY (seller_id) REFERENCES user(id)
) ;;__STMT_END__;;

-- 收藏表
CREATE TABLE IF NOT EXISTS favorite (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    product_id INTEGER NOT NULL,
    create_time TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    UNIQUE(user_id, product_id),
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (product_id) REFERENCES product(id)
) ;;__STMT_END__;;

-- 评价表
CREATE TABLE IF NOT EXISTS review (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    order_id INTEGER NOT NULL UNIQUE,
    product_id INTEGER NOT NULL,
    buyer_id INTEGER NOT NULL,
    seller_id INTEGER NOT NULL,
    rating INTEGER NOT NULL CHECK(rating BETWEEN 1 AND 5),
    content TEXT,
    create_time TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    FOREIGN KEY (order_id) REFERENCES order_info(id),
    FOREIGN KEY (product_id) REFERENCES product(id),
    FOREIGN KEY (buyer_id) REFERENCES user(id),
    FOREIGN KEY (seller_id) REFERENCES user(id)
) ;;__STMT_END__;;

-- 举报表
CREATE TABLE IF NOT EXISTS report (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    reporter_id INTEGER NOT NULL,
    product_id INTEGER,
    reported_user_id INTEGER,
    reason TEXT NOT NULL,
    description TEXT,
    status TEXT NOT NULL DEFAULT 'pending' CHECK(status IN ('pending', 'processed', 'rejected')),
    handle_result TEXT,
    create_time TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    handle_time TEXT,
    FOREIGN KEY (reporter_id) REFERENCES user(id),
    FOREIGN KEY (product_id) REFERENCES product(id),
    FOREIGN KEY (reported_user_id) REFERENCES user(id)
) ;;__STMT_END__;;

-- 管理员操作日志表
CREATE TABLE IF NOT EXISTS admin_log (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    admin_id INTEGER NOT NULL,
    action_type TEXT NOT NULL,
    target_type TEXT NOT NULL,
    target_id INTEGER,
    content TEXT,
    create_time TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    FOREIGN KEY (admin_id) REFERENCES user(id)
) ;;__STMT_END__;;

-- 索引
CREATE INDEX IF NOT EXISTS idx_user_username ON user(username) ;;__STMT_END__;;
CREATE INDEX IF NOT EXISTS idx_user_student_no ON user(student_no) ;;__STMT_END__;;
CREATE INDEX IF NOT EXISTS idx_product_name ON product(name) ;;__STMT_END__;;
CREATE INDEX IF NOT EXISTS idx_product_category ON product(category_id) ;;__STMT_END__;;
CREATE INDEX IF NOT EXISTS idx_product_status ON product(status) ;;__STMT_END__;;
CREATE INDEX IF NOT EXISTS idx_product_create_time ON product(create_time) ;;__STMT_END__;;
CREATE INDEX IF NOT EXISTS idx_order_buyer ON order_info(buyer_id) ;;__STMT_END__;;
CREATE INDEX IF NOT EXISTS idx_order_seller ON order_info(seller_id) ;;__STMT_END__;;
CREATE INDEX IF NOT EXISTS idx_order_product ON order_info(product_id) ;;__STMT_END__;;
CREATE INDEX IF NOT EXISTS idx_favorite_user_product ON favorite(user_id, product_id) ;;__STMT_END__;;
CREATE INDEX IF NOT EXISTS idx_review_product ON review(product_id) ;;__STMT_END__;;
CREATE INDEX IF NOT EXISTS idx_report_status ON report(status) ;;__STMT_END__;;

-- 视图
CREATE VIEW IF NOT EXISTS v_product_detail AS
SELECT
    p.id AS product_id,
    p.name AS product_name,
    p.description,
    p.price,
    p.image_url,
    p.condition_level,
    p.status,
    p.view_count,
    p.create_time,
    u.id AS seller_id,
    u.username AS seller_name,
    c.id AS category_id,
    c.name AS category_name
FROM product p
LEFT JOIN user u ON p.seller_id = u.id
LEFT JOIN category c ON p.category_id = c.id ;;__STMT_END__;;

CREATE VIEW IF NOT EXISTS v_order_detail AS
SELECT
    o.id AS order_id,
    o.total_amount,
    o.status AS order_status,
    o.create_time,
    o.finish_time,
    p.id AS product_id,
    p.name AS product_name,
    b.id AS buyer_id,
    b.username AS buyer_name,
    s.id AS seller_id,
    s.username AS seller_name
FROM order_info o
LEFT JOIN product p ON o.product_id = p.id
LEFT JOIN user b ON o.buyer_id = b.id
LEFT JOIN user s ON o.seller_id = s.id ;;__STMT_END__;;

CREATE VIEW IF NOT EXISTS v_category_product_count AS
SELECT
    c.id AS category_id,
    c.name AS category_name,
    COUNT(p.id) AS product_count
FROM category c
LEFT JOIN product p ON c.id = p.category_id
GROUP BY c.id, c.name ;;__STMT_END__;;

-- 触发器
CREATE TRIGGER IF NOT EXISTS trg_user_update_time
AFTER UPDATE ON user
FOR EACH ROW
BEGIN
    UPDATE user
    SET update_time = datetime('now', 'localtime')
    WHERE id = OLD.id;
END ;;__STMT_END__;;

CREATE TRIGGER IF NOT EXISTS trg_category_update_time
AFTER UPDATE ON category
FOR EACH ROW
BEGIN
    UPDATE category
    SET update_time = datetime('now', 'localtime')
    WHERE id = OLD.id;
END ;;__STMT_END__;;

CREATE TRIGGER IF NOT EXISTS trg_product_update_time
AFTER UPDATE ON product
FOR EACH ROW
BEGIN
    UPDATE product
    SET update_time = datetime('now', 'localtime')
    WHERE id = OLD.id;
END ;;__STMT_END__;;
