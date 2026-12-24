package com.pig4cloud.pig.inv.model;

import java.time.Instant;

/**
 * 库存记录：skuId 唯一，quantity 总库存、lockedQuantity 已锁定（下单预占）。
 * version 为乐观锁字段；演示版由仓储 synchronized + CAS 模拟，扣减不得为负。
 */
public record Inventory(long id, long skuId, long quantity, long lockedQuantity, long version, Instant updatedAt) {

	/** 可用库存 = 总库存 - 已锁定。 */
	public long availableQuantity() {
		return quantity - lockedQuantity;
	}

}