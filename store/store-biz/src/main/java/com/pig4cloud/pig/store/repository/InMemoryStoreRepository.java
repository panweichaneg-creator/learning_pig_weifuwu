package com.pig4cloud.pig.store.repository;

import com.pig4cloud.pig.store.model.CreateStoreRequest;
import com.pig4cloud.pig.store.model.ShiftRecord;
import com.pig4cloud.pig.store.model.ShiftType;
import com.pig4cloud.pig.store.model.Store;
import com.pig4cloud.pig.store.model.StoreStatus;
import com.pig4cloud.pig.store.model.StoreStockItem;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存仓储：门店档案、交接班记录与门店库存。演示用，重启即清空。
 * 预置两个演示门店（ST001/ST002）便于联调。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 STORE 子系统需求说明
@Repository
public class InMemoryStoreRepository {

	private final AtomicLong storeId = new AtomicLong();

	private final AtomicLong shiftId = new AtomicLong();

	private final AtomicLong stockItemId = new AtomicLong();

	private final Map<Long, Store> stores = new ConcurrentHashMap<>();

	private final Map<String, Long> storeCodeIndex = new ConcurrentHashMap<>();

	private final List<ShiftRecord> shifts = java.util.Collections.synchronizedList(new java.util.ArrayList<>());

	private final List<StoreStockItem> stockItems = java.util.Collections.synchronizedList(new java.util.ArrayList<>());

	public InMemoryStoreRepository() {
		saveStore(new CreateStoreRequest("ST001", "智慧零售旗舰一店", "校园东路 1 号", "王店长"));
		saveStore(new CreateStoreRequest("ST002", "智慧零售社区二店", "安居路 22 号", "李店长"));
	}

	public Store saveStore(CreateStoreRequest request) {
		Store store = new Store(storeId.incrementAndGet(), request.storeCode(), request.name(), request.address(),
				request.manager(), StoreStatus.OPEN);
		stores.put(store.id(), store);
		storeCodeIndex.put(store.storeCode(), store.id());
		return store;
	}

	public List<Store> findAllStores() {
		return stores.values().stream().sorted(Comparator.comparingLong(Store::id)).toList();
	}

	public Optional<Store> findStore(long id) {
		return Optional.ofNullable(stores.get(id));
	}

	public boolean storeCodeExists(String storeCode) {
		return storeCodeIndex.containsKey(storeCode);
	}

	public Store updateStatus(long id, StoreStatus status) {
		Store store = stores.get(id);
		if (store != null) {
			Store updated = store.withStatus(status);
			stores.put(id, updated);
			return updated;
		}
		return null;
	}

	public ShiftRecord saveShift(long storeId, ShiftType type, String operator, long amount) {
		ShiftRecord record = new ShiftRecord(shiftId.incrementAndGet(), storeId, type, operator, amount, Instant.now());
		shifts.add(record);
		return record;
	}

	public List<ShiftRecord> findShiftsByStore(long storeId) {
		return shifts.stream().filter(s -> s.storeId() == storeId)
				.sorted(Comparator.comparingLong(ShiftRecord::id)).toList();
	}

	public Optional<StoreStockItem> findStockItem(long storeId, long skuId) {
		return stockItems.stream().filter(item -> item.storeId() == storeId && item.skuId() == skuId).findFirst();
	}

	public List<StoreStockItem> findStockByStore(long storeId) {
		return stockItems.stream().filter(item -> item.storeId() == storeId)
				.sorted(Comparator.comparingLong(StoreStockItem::skuId)).toList();
	}

	public StoreStockItem saveOrUpdateStock(long storeId, long skuId, long quantity) {
		Optional<StoreStockItem> existing = findStockItem(storeId, skuId);
		if (existing.isPresent()) {
			StoreStockItem updated = new StoreStockItem(existing.get().id(), storeId, skuId, quantity);
			stockItems.removeIf(item -> item.id() == updated.id());
			stockItems.add(updated);
			return updated;
		}
		StoreStockItem item = new StoreStockItem(stockItemId.incrementAndGet(), storeId, skuId, quantity);
		stockItems.add(item);
		return item;
	}

}
