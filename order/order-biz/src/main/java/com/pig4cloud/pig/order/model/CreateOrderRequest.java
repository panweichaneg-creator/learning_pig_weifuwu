package com.pig4cloud.pig.order.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** 创建订单请求：items 非空；couponId 可空（有券时调 MKT 核销）。 */
public record CreateOrderRequest(@NotNull @Min(1) Long userId, @NotEmpty List<@Valid OrderItemForm> items,
		Long couponId) {

	/** 下单行项目：skuId + 单价 + 数量；productName 可空（由 PROD 补全，规划中）。 */
	public record OrderItemForm(@NotNull String skuId, @NotNull @Min(0) Long price,
			@NotNull @Min(1) Integer quantity, String productName) {

	}

}