# AGENTS.md

## 1. 项目说明

本项目为“校园二手交易平台管理系统”，属于大二数据库课程大作业项目。

系统面向校园二手物品交易场景，主要实现用户注册登录、商品发布、商品浏览、商品搜索、订单交易、商品收藏、交易评价、违规举报和管理员后台管理等功能。

项目重点不是复杂的互联网高并发架构，而是通过一个完整的小型数据库应用系统，体现数据库课程中的核心知识点，包括：

* 需求分析
* E-R 图设计
* 关系模式设计
* 数据表设计
* 主键和外键约束
* 唯一约束、非空约束、检查约束
* SQL 查询
* 多表连接查询
* 索引设计
* 事务控制
* 视图和触发器
* 基础权限管理

开发过程中应优先保证数据库结构清晰、业务流程完整、代码简单可读、便于课程答辩展示。

---

## 2. 技术栈

后端技术：

* Java
* Spring Boot
* MyBatis
* SQLite
* SQLite JDBC
* Maven

前端技术：

* HTML
* CSS
* JavaScript

可选前端方案：

* Vue
* Element Plus
* Bootstrap

数据库：

* SQLite
* 数据库文件：`data/campus_trade.db`

开发工具建议：

* IntelliJ IDEA
* VS Code
* DB Browser for SQLite
* DBeaver
* Apifox / Postman

---

## 3. 项目定位

本项目定位为课程设计和本地演示系统，不是真实上线的大型交易平台。

因此开发时应注意：

* 不需要复杂微服务架构。
* 不需要高并发设计。
* 不需要接入真实支付系统。
* 不需要真实物流系统。
* 不需要复杂推荐算法。
* 不需要过度封装。
* 不需要引入过多第三方依赖。

应重点完成：

* 数据库表结构设计。
* 核心业务流程。
* 后端接口。
* 基础前端页面。
* 可演示的数据样例。
* 清晰的课程报告支撑材料。

---

## 4. 核心业务模块

系统主要模块如下：

```text
校园二手交易平台管理系统
├── 用户管理模块
├── 商品分类模块
├── 商品管理模块
├── 订单管理模块
├── 收藏管理模块
├── 评价管理模块
├── 举报管理模块
├── 管理员后台模块
├── 统计分析模块
├── 文件上传模块
└── 前端页面模块
```

核心模块优先级：

```text
1. 基础工程模块
2. 数据库初始化模块
3. 用户管理模块
4. 商品分类模块
5. 商品管理模块
6. 订单管理模块
7. 收藏管理模块
8. 评价管理模块
9. 举报管理模块
10. 管理员后台模块
11. 统计分析模块
12. 前端页面模块
```

---

## 5. 推荐目录结构

后端目录结构建议如下：

```text
campus-trade-backend
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com.example.campustrade
│   │   │       ├── CampusTradeApplication.java
│   │   │       ├── controller
│   │   │       ├── service
│   │   │       ├── service.impl
│   │   │       ├── mapper
│   │   │       ├── entity
│   │   │       ├── dto
│   │   │       ├── vo
│   │   │       ├── common
│   │   │       ├── config
│   │   │       └── exception
│   │   └── resources
│   │       ├── mapper
│   │       ├── application.properties
│   │       ├── schema.sql
│   │       ├── init_data.sql
│   │       └── test_data.sql
│   └── test
├── data
│   └── campus_trade.db
├── uploads
│   └── products
├── pom.xml
└── README.md
```

普通 HTML 前端目录结构建议如下：

```text
frontend
├── index.html
├── login.html
├── register.html
├── product-detail.html
├── publish.html
├── my-products.html
├── my-orders.html
├── my-favorites.html
├── profile.html
├── admin.html
├── css
├── js
└── images
```

如果使用 Vue，目录结构建议如下：

```text
campus-trade-frontend
├── src
│   ├── api
│   ├── views
│   ├── components
│   ├── router
│   ├── assets
│   └── main.js
├── public
├── package.json
└── README.md
```

---

## 6. 数据库设计要求

数据库使用 SQLite。

数据库文件路径：

```text
data/campus_trade.db
```

必须包含以下核心表：

```text
user
category
product
order_info
favorite
review
report
admin_log
```

必须准备以下 SQL 文件：

```text
schema.sql
init_data.sql
test_data.sql
```

文件说明：

* `schema.sql`：建表语句、索引、视图、触发器。
* `init_data.sql`：初始化管理员账号、商品分类等基础数据。
* `test_data.sql`：答辩演示用测试数据。

SQLite 外键必须开启：

```sql
PRAGMA foreign_keys = ON;
```

---

## 7. 数据表说明

### 7.1 user 表

用于存储用户和管理员信息。

主要字段：

```text
id
username
password
student_no
phone
email
avatar
role
status
create_time
update_time
```

要求：

* `id` 为主键。
* `username` 唯一。
* `student_no` 唯一。
* `phone` 唯一。
* `email` 唯一。
* `role` 只能为 `user` 或 `admin`。
* `status` 只能为 `normal` 或 `disabled`。
* 密码不应明文存储。

### 7.2 category 表

用于存储商品分类。

主要字段：

```text
id
name
description
status
create_time
update_time
```

要求：

* 分类名称不能为空。
* 分类名称不能重复。
* 分类状态包括 `enabled` 和 `disabled`。

### 7.3 product 表

用于存储二手商品信息。

主要字段：

```text
id
seller_id
category_id
name
description
price
image_url
condition_level
status
view_count
create_time
update_time
```

要求：

* `seller_id` 引用 `user(id)`。
* `category_id` 引用 `category(id)`。
* 商品价格不能小于 0。
* 商品状态包括 `on_sale`、`trading`、`sold`、`off_shelf`、`deleted`。
* 商品成色包括 `new`、`almost_new`、`good`、`normal`、`old`。

### 7.4 order_info 表

用于存储订单信息。

主要字段：

```text
id
product_id
buyer_id
seller_id
total_amount
status
remark
create_time
finish_time
update_time
```

要求：

* `product_id` 引用 `product(id)`。
* `buyer_id` 引用 `user(id)`。
* `seller_id` 引用 `user(id)`。
* 订单金额不能小于 0。
* 订单状态包括 `pending`、`trading`、`finished`、`cancelled`。
* 创建订单、取消订单、完成订单必须保证事务一致性。

### 7.5 favorite 表

用于存储用户收藏商品关系。

主要字段：

```text
id
user_id
product_id
create_time
```

要求：

* `user_id` 引用 `user(id)`。
* `product_id` 引用 `product(id)`。
* `user_id + product_id` 必须唯一。
* 同一用户不能重复收藏同一商品。

### 7.6 review 表

用于存储商品评价。

主要字段：

```text
id
order_id
product_id
buyer_id
seller_id
rating
content
create_time
```

要求：

* `order_id` 引用 `order_info(id)`。
* 一个订单只能评价一次。
* 评分范围为 1 到 5。
* 只有已完成订单可以评价。

### 7.7 report 表

用于存储举报信息。

主要字段：

```text
id
reporter_id
product_id
reported_user_id
reason
description
status
handle_result
create_time
handle_time
```

要求：

* 举报原因不能为空。
* 举报状态包括 `pending`、`processed`、`rejected`。
* 管理员处理举报后应更新处理状态和处理结果。

### 7.8 admin_log 表

用于存储管理员操作日志。

主要字段：

```text
id
admin_id
action_type
target_type
target_id
content
create_time
```

要求：

* 管理员处理举报、下架商品、禁用用户等重要操作应写入日志。

---

## 8. 后端开发规范

后端采用分层结构：

```text
Controller -> Service -> Mapper -> SQLite
```

各层职责：

### Controller 层

职责：

* 接收前端请求。
* 进行简单参数校验。
* 调用 Service。
* 返回统一响应结果。

禁止：

* 不要在 Controller 中直接写 SQL。
* 不要在 Controller 中写复杂业务逻辑。
* 不要在 Controller 中直接访问数据库。

### Service 层

职责：

* 编写核心业务逻辑。
* 处理权限判断。
* 处理状态判断。
* 处理事务控制。
* 调用 Mapper 访问数据库。

重点：

* 创建订单、取消订单、完成订单必须在 Service 层使用事务。
* 修改商品、订单、举报状态前必须校验当前状态是否合法。

### Mapper 层

职责：

* 编写 SQL 查询。
* 执行数据库增删改查。
* 处理多表关联查询和统计查询。

要求：

* SQL 语句尽量清晰。
* 复杂 SQL 写在 Mapper XML 中。
* 简单 SQL 可以使用注解。
* 不要在 Mapper 中写业务判断逻辑。

### Entity 层

职责：

* 对应数据库表结构。
* 字段名应与数据库字段保持一致或通过映射明确对应。

### DTO 层

职责：

* 接收前端请求参数。
* 用于注册、登录、发布商品、创建订单、提交评价等场景。

### VO 层

职责：

* 返回前端展示数据。
* 避免直接把 Entity 全部返回给前端。
* 不要返回用户密码等敏感字段。

---

## 9. 统一响应格式

所有接口统一返回 JSON 格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

错误响应示例：

```json
{
  "code": 400,
  "message": "请求参数错误",
  "data": null
}
```

建议状态码：

```text
200 操作成功
400 请求参数错误
401 未登录或登录失效
403 无权限
404 数据不存在
500 系统内部错误
```

---

## 10. 接口设计规范

接口采用 RESTful 风格。

常见接口前缀：

```text
/api/users
/api/products
/api/categories
/api/orders
/api/favorites
/api/reviews
/api/reports
/api/admin
/api/files
```

请求方式规范：

```text
GET 查询数据
POST 新增数据
PUT 修改数据
DELETE 删除数据
```

接口命名示例：

```text
POST   /api/users/register
POST   /api/users/login
GET    /api/products
GET    /api/products/{id}
POST   /api/products
PUT    /api/products/{id}
DELETE /api/products/{id}
POST   /api/orders
PUT    /api/orders/{id}/cancel
PUT    /api/orders/{id}/finish
POST   /api/reports
PUT    /api/admin/reports/{id}/handle
```

---

## 11. 权限控制要求

系统角色包括：

```text
user
admin
```

权限要求：

* 未登录用户只能访问登录、注册、商品浏览接口。
* 普通用户可以发布商品、购买商品、收藏商品、评价订单、提交举报。
* 普通用户只能修改自己发布的商品。
* 普通用户只能查看自己的订单和收藏。
* 管理员可以访问 `/api/admin/**` 接口。
* 普通用户禁止访问管理员接口。
* 管理员处理关键数据时应记录操作日志。

---

## 12. 核心业务规则

### 12.1 用户规则

* 用户名不能为空。
* 用户名不能重复。
* 禁用用户不能登录。
* 用户密码不应明文存储。
* 普通用户不能访问管理员后台。

### 12.2 商品规则

* 商品必须有发布者。
* 商品必须属于一个有效分类。
* 商品价格不能小于 0。
* 用户只能修改自己的商品。
* 已售出商品不能被再次购买。
* 下架商品不应出现在普通商品列表中。
* 删除商品优先使用逻辑删除，即修改 `status` 为 `deleted`。

### 12.3 订单规则

* 用户不能购买自己发布的商品。
* 商品必须处于 `on_sale` 状态才允许下单。
* 创建订单时必须同时修改商品状态。
* 取消订单时必须恢复商品状态。
* 完成订单时必须修改商品状态为 `sold`。
* 订单相关操作必须使用事务。

### 12.4 收藏规则

* 用户必须登录后才能收藏商品。
* 用户不能重复收藏同一商品。
* 取消收藏时只能取消自己的收藏。

### 12.5 评价规则

* 只有买家可以评价自己的订单。
* 只有 `finished` 状态订单可以评价。
* 一个订单只能评价一次。
* 评分必须在 1 到 5 之间。

### 12.6 举报规则

* 用户必须登录后才能举报。
* 举报原因不能为空。
* 举报对象可以是商品，也可以是用户。
* 管理员处理举报后必须更新举报状态。
* 重要处理操作应写入 `admin_log`。

---

## 13. 事务要求

以下操作必须使用事务：

### 创建订单

必须保证：

```text
1. 查询商品状态
2. 创建订单记录
3. 修改商品状态为 trading
```

以上操作要么全部成功，要么全部失败。

### 取消订单

必须保证：

```text
1. 修改订单状态为 cancelled
2. 修改商品状态为 on_sale
```

以上操作要么全部成功，要么全部失败。

### 完成订单

必须保证：

```text
1. 修改订单状态为 finished
2. 修改商品状态为 sold
3. 设置订单完成时间
```

以上操作要么全部成功，要么全部失败。

---

## 14. SQLite 使用注意事项

必须注意：

* SQLite 不需要独立数据库服务器。
* SQLite 数据库文件存储在 `data/campus_trade.db`。
* SQLite 外键需要开启。
* 时间字段建议使用 TEXT 类型。
* 时间格式统一为 `YYYY-MM-DD HH:MM:SS`。
* 图片不要直接存储到 SQLite 中，只保存图片路径。
* 不使用 MySQL 特有语法。
* 不使用 MySQL 存储过程。
* 分页、时间函数、自增主键语法应使用 SQLite 写法。

SQLite 建议连接配置：

```properties
spring.datasource.driver-class-name=org.sqlite.JDBC
spring.datasource.url=jdbc:sqlite:./data/campus_trade.db
```

---

## 15. 文件上传规范

商品图片上传目录：

```text
uploads/products/
```

数据库中只保存图片路径：

```text
/uploads/products/book_001.jpg
```

要求：

* 不要把图片二进制存入数据库。
* 上传文件名应避免重复。
* 只允许上传图片类型。
* 商品删除时可以保留图片，也可以根据需要删除图片。
* 文件上传模块不是本课程重点，可以简化实现。

---

## 16. 前端开发规范

前端页面应简单清晰，重点展示功能流程。

普通用户页面包括：

```text
登录页面
注册页面
商品首页
商品详情页面
商品发布页面
我的商品页面
我的订单页面
我的收藏页面
个人中心页面
评价页面
举报页面
```

管理员页面包括：

```text
管理员首页
用户管理页面
商品管理页面
分类管理页面
订单管理页面
举报管理页面
评价管理页面
统计分析页面
操作日志页面
```

前端要求：

* 页面不需要过度美化。
* 功能入口要清晰。
* 表格展示要清楚。
* 表单校验要基本完整。
* 操作成功和失败要有提示。
* 管理员页面和普通用户页面要区分。

---

## 17. 测试要求

每个模块完成后都需要进行基本测试。

### 用户模块测试

* 用户注册成功。
* 重复用户名注册失败。
* 用户登录成功。
* 密码错误登录失败。
* 禁用用户登录失败。
* 普通用户访问管理员接口失败。

### 商品模块测试

* 发布商品成功。
* 商品价格为负数失败。
* 查询商品列表成功。
* 搜索商品成功。
* 修改自己的商品成功。
* 修改他人商品失败。
* 下架商品后普通列表不显示。

### 订单模块测试

* 创建订单成功。
* 购买自己的商品失败。
* 已售商品再次购买失败。
* 取消订单后商品状态恢复。
* 完成订单后商品状态为 sold。
* 订单事务一致性正确。

### 收藏模块测试

* 收藏商品成功。
* 重复收藏失败。
* 取消收藏成功。
* 我的收藏列表正确。

### 评价模块测试

* 已完成订单可以评价。
* 未完成订单不能评价。
* 重复评价失败。
* 评分超出范围失败。

### 举报模块测试

* 提交举报成功。
* 举报原因为空失败。
* 管理员处理举报成功。
* 举报状态更新正确。
* 管理员操作日志写入正确。

---

## 18. 代码风格要求

后端代码要求：

* 类名使用大驼峰命名。
* 方法名和变量名使用小驼峰命名。
* 数据库字段使用下划线命名。
* Controller 方法命名应表达业务含义。
* Service 方法应清晰表达业务动作。
* SQL 语句不要过度复杂。
* 关键业务逻辑需要添加简短注释。
* 不要写无用代码。
* 不要保留大量调试输出。
* 不要把密码、密钥等敏感信息写死在代码中。

命名示例：

```text
UserController
ProductService
OrderMapper
ProductCreateDTO
OrderDetailVO
createOrder
cancelOrder
finishOrder
```

---

## 19. 禁止事项

开发过程中禁止以下做法：

* 禁止使用 MySQL 专属语法。
* 禁止在 Controller 中直接写 SQL。
* 禁止把所有业务都写在一个类中。
* 禁止绕过 Service 层直接调用 Mapper。
* 禁止明文返回用户密码。
* 禁止普通用户访问管理员接口。
* 禁止用户修改他人商品。
* 禁止用户查看他人订单。
* 禁止订单和商品状态不一致。
* 禁止重复收藏同一个商品。
* 禁止一个订单重复评价。
* 禁止把图片二进制直接存入 SQLite。
* 禁止引入与课程项目无关的复杂技术。
* 禁止为了炫技而过度设计。

---

## 20. 开发顺序建议

推荐按照以下顺序开发：

```text
1. 创建项目基础结构
2. 配置 Spring Boot、MyBatis、SQLite
3. 编写 schema.sql、init_data.sql、test_data.sql
4. 实现统一响应和异常处理
5. 实现用户注册登录
6. 实现商品分类
7. 实现商品发布和查询
8. 实现商品详情和搜索
9. 实现订单创建、取消、完成
10. 实现收藏功能
11. 实现评价功能
12. 实现举报功能
13. 实现管理员后台
14. 实现统计分析
15. 实现前端页面
16. 完成系统联调
17. 准备答辩演示数据
```

每完成一个阶段，都应保证项目可以正常启动，已有功能不被破坏。

---

## 21. 答辩展示重点

答辩时应重点展示：

* 系统需求背景。
* 数据库 E-R 图。
* 数据表结构。
* 主键和外键设计。
* 用户、商品、订单之间的关系。
* 收藏表体现多对多关系。
* 订单和评价的一对一关系。
* 商品分类统计。
* 订单事务控制。
* SQLite 数据库文件。
* 商品发布、购买、评价、举报完整流程。
* 管理员后台管理功能。

不要只展示页面，要重点说明数据库设计和 SQL 查询。

---

## 22. 最小可交付版本

如果开发时间不足，必须优先完成最小可交付版本。

最小版本必须包含：

```text
用户注册登录
商品分类
商品发布
商品列表
商品详情
订单创建
我的订单
SQLite 数据库表结构
基础测试数据
```

可选增强功能：

```text
收藏
评价
举报
管理员后台
统计分析
图片上传
```

最小版本也必须保证数据库结构完整、业务流程可演示。

---

## 23. 项目目标总结

本项目的最终目标是完成一个结构清晰、功能完整、能够体现数据库课程知识点的校园二手交易平台管理系统。

开发时应始终围绕以下重点：

```text
数据库设计清晰
表关系正确
SQL 查询可运行
业务流程完整
代码结构简单
本地演示稳定
课程报告好写
```

不要为了复杂而复杂，应优先完成核心功能和数据库设计。
