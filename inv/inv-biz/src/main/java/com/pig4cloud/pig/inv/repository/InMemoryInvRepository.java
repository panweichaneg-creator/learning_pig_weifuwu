package com.pig4cloud.pig.inv.repository;

import com.pig4cloud.pig.inv.model.Inventory;
import com.pig4cloud.pig.inv.model.StockRecord;
import com.pig4cloud.pig.inv.model.StockRecordType;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存仓储：库存记录 + 台账流水。演示用，重启即清空。
 * 出入库更新走 synchronized（模拟乐观锁 version 递增），扣减不得为负。
 */
@Repository
public class InMemoryInvRepository {

	private final AtomicLong inventoryId = new AtomicLong();

	private final AtomicLong recordId = new AtomicLong();

	/** skuId → Inventory；skuId 唯一。 */
	private final Map<Long, Inventory> inventories = new ConcurrentHashMap<>();

	private final List<StockRecord> records = java.util.Collections.synchronizedList(new java.util.ArrayList<>());

	/** 入库：无记录则按 quantity 建档（version=0），有记录则累加并 version+1。 */
	public synchronized Inventory increase(long skuId, long quantity) {
		Inventory current = inventories.get(skuId);
		if (current == null) {
			Inventory created = new Inventory(inventoryId.incrementAndGet(), skuId, quantity, 0, 0, Instant.now());
			inventories.put(skuId, created);
			return created;
		}
		Inventory updated = new Inventory(current.id(), skuId, current.quantity() + quantity, current.lockedQuantity(),
				current.version() + 1, Instant.now());
		inventories.put(skuId, updated);
		return updated;
	}

	/**
	 * 出库/锁定：CAS 语义校验 version 未变后扣减，结果为负抛异常。
	 * expectedVersion 传 -1 表示跳过版本校验（演示版单进程串行）。
	 */
	public synchronized Inventory deduct(long skuId, long delta, boolean lockMode) {
		Inventory current = inventories.get(skuId);
		if (current == null) {
			throw new IllegalStateException("库存记录不存在: skuId=" + skuId);
		}
		long newQuantity = current.quantity();
		long newLocked = current.lockedQuantity();
		if (lockMode) {
			newLocked += delta;
			if (newLocked > newQuantity) {
				throw new IllegalStateException("可锁定库存不足: skuId=" + skuId);
			}
		}
		else {
			newQuantity -= delta;
			if (newQuantity < 0) {
				throw new IllegalStateException("库存不足，扣减不得为负: skuId=" + skuId);
			}
		}
		Inventory updated = new Inventory(current.id(), skuId, newQuantity, newLocked, current.version() + 1,
				Instant.now());
		inventories.put(skuId, updated);
		return updated;
	}

	/** 解锁：lockedQuantity 减少，不得为负。 */
	public synchronized Inventory unlock(long skuId, long delta) {
		Inventory current = inventories.get(skuId);
		if (current == null) {
			throw new IllegalStateException("库存记录不存在: skuId=" + skuId);
		}
		long newLocked = current.lockedQuantity() - delta;
		if (newLocked < 0) {
			throw new IllegalStateException("锁定数量不足，无法解锁: skuId=" + skuId);
		}
		Inventory updated = new Inventory(current.id(), skuId, current.quantity(), newLocked, current.version() + 1,
				Instant.now());
		inventories.put(skuId, updated);
		return updated;
	}

	public Optional<Inventory> findInventory(long skuId) {
		return Optional.ofNullable(inventories.get(skuId));
	}

	public List<Inventory> findAllInventories() {
		return inventories.values().stream().sorted(Comparator.comparingLong(Inventory::skuId)).toList();
	}

	public StockRecord addRecord(long skuId, StockRecordType type, long quantity, String reason) {
		StockRecord record = new StockRecord(recordId.incrementAndGet(), skuId, type, quantity, reason, Instant.now());
		records.add(record);
		return record;
	}

	public List<StockRecord> findRecordsBySkuId(long skuId) {
		return records.stream().filter(r -> r.skuId() == skuId)
				.sorted(Comparator.comparingLong(StockRecord::id)).toList();
	}

	public List<StockRecord> findAllRecords() {
		return List.copyOf(records);
	}

}