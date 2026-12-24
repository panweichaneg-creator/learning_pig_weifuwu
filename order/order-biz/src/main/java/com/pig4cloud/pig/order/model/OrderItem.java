package com.pig4cloud.pig.order.model;

/**
 * 订单明细行：skuId 引用 PROD 商品（规划中），price 为下单时单价快照。
 */
public record OrderItem(long id, long orderId, String skuId, String productName, long price, int quantity) {

}