package com.example.campustrade.common;

public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "没有权限访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    USERNAME_EXISTS(1003, "用户名已存在"),
    PASSWORD_ERROR(1004, "密码错误"),
    USER_DISABLED(1005, "用户已被禁用"),

    PRODUCT_NOT_FOUND(2001, "商品不存在"),
    PRODUCT_OFF_SHELF(2002, "商品已下架"),
    PRODUCT_SOLD(2003, "商品已售出"),
    PRODUCT_PRICE_ERROR(2004, "商品价格不合法"),
    PRODUCT_STATUS_ERROR(2008, "商品状态不允许此操作"),
    CATEGORY_NOT_FOUND(2005, "分类不存在"),
    CATEGORY_NAME_EXISTS(2006, "分类名称已存在"),
    CATEGORY_HAS_PRODUCTS(2007, "分类下存在商品，无法删除"),

    ORDER_NOT_FOUND(3001, "订单不存在"),
    ORDER_STATUS_ERROR(3002, "订单状态不允许此操作"),
    CANNOT_BUY_OWN_PRODUCT(3003, "不能购买自己发布的商品"),

    FAVORITE_ALREADY_EXISTS(4001, "已经收藏过该商品"),
    FAVORITE_NOT_FOUND(4002, "收藏记录不存在"),

    REVIEW_ALREADY_EXISTS(5001, "该订单已评价"),
    REVIEW_ORDER_NOT_FINISHED(5002, "订单未完成，不能评价"),
    REVIEW_RATING_ERROR(5003, "评分必须在1-5之间"),
    REVIEW_NOT_FOUND(5004, "评价不存在"),

    REPORT_REASON_EMPTY(6001, "举报原因不能为空"),
    REPORT_NOT_FOUND(6002, "举报记录不存在"),
    REPORT_STATUS_ERROR(6003, "举报状态不允许此操作"),
    REPORT_TARGET_EMPTY(6004, "举报对象不能为空"),

    FILE_UPLOAD_ERROR(7001, "文件上传失败"),
    FILE_TYPE_ERROR(7002, "不支持的文件类型"),
    FILE_SIZE_EXCEEDED(7003, "文件大小超出限制");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() { return code; }
    public String getMessage() { return message; }
}
