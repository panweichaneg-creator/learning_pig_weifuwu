package com.pig4cloud.pig.inv.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** 出入库/锁定解锁请求体：skuId + 数量（正整数）+ 可选原因。 */
public record StockOperationRequest(@NotNull @Positive long skuId, @NotNull @Positive long quantity,
		@Size(max = 200) String reason) {

}