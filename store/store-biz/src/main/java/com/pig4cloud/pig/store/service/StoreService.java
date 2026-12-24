package com.pig4cloud.pig.store.service;

import com.pig4cloud.pig.store.model.AdjustStockRequest;
import com.pig4cloud.pig.store.model.CreateStoreRequest;
import com.pig4cloud.pig.store.model.RecordShiftRequest;
import com.pig4cloud.pig.store.model.ShiftRecord;
import com.pig4cloud.pig.store.model.Store;
import com.pig4cloud.pig.store.model.StoreStatus;
import com.pig4cloud.pig.store.model.StoreStockItem;
import com.pig4cloud.pig.store.repository.InMemoryStoreRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 门店运营服务：门店档案 CRUD、营业状态切换、交接班记录与门店库存调整。
 * 业务规则：storeCode 唯一；CLOSED 门店不能再次停业；停业门店不能记交接班；库存调整后不得为负。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 STORE 子系统需求说明
@Service
public class StoreService {

	private final InMemoryStoreRepository repository;

	public StoreService(InMemoryStoreRepository repository) {
		this.repository = repository;
	}

	public Store createStore(CreateStoreRequest request) {
		if (repository.storeCodeExists(request.storeCode())) {
			throw new IllegalArgumentException("门店编码已存在: " + request.storeCode());
		}
		return repository.saveStore(request);
	}

	public List<Store> listStores(String keyword) {
		List<Store> all = repository.findAllStores();
		if (keyword == null || keyword.isBlank()) {
			return all;
		}
		String kw = keyword.trim().toLowerCase();
		return all.stream()
				.filter(s -> s.name().toLowerCase().contains(kw) || s.storeCode().toLowerCase().contains(kw)
						|| s.manager().toLowerCase().contains(kw))
				.toList();
	}

	public Store getStore(long id) {
		return repository.findStore(id).orElseThrow(() -> new IllegalArgumentException("门店不存在: " + id));
	}

	/**
	 * 切换营业状态。OPEN→CLOSED 为停业；已停业的门店不能再次停业（防止重复操作）。
	 */
	public Store changeStatus(long id, StoreStatus status) {
		Store store = getStore(id);
		if (status == StoreStatus.CLOSED && store.status() == StoreStatus.CLOSED) {
			throw new IllegalStateException("门店已处于停业状态，不能重复停业: " + store.storeCode());
		}
		return repository.updateStatus(id, status);
	}

	/**
	 * 记录开班/交班现金。仅营业中的门店可记录，避免停业期间产生流水。
	 */
	public ShiftRecord recordShift(long storeId, RecordShiftRequest request) {
		Store store = getStore(storeId);
		if (store.status() != StoreStatus.OPEN) {
			throw new IllegalStateException("门店非营业状态，不能记录交接班: " + store.storeCode());
		}
		return repository.saveShift(storeId, request.type(), request.operator(), request.amount());
	}

	public List<ShiftRecord> listShifts(long storeId) {
		getStore(storeId);
		return repository.findShiftsByStore(storeId);
	}

	public List<StoreStockItem> listStock(long storeId) {
		getStore(storeId);
		return repository.findStockByStore(storeId);
	}

	/**
	 * 调整门店库存：delta 正数入库、负数出库；调整后数量不能为负。
	 */
	public StoreStockItem adjustStock(AdjustStockRequest request) {
		getStore(request.storeId());
		long current = repository.findStockItem(request.storeId(), request.skuId()).map(StoreStockItem::quantity).orElse(0L);
		long target = current + request.delta();
		if (target < 0) {
			throw new IllegalArgumentException("库存不足，调整后数量不能为负: storeId=" + request.storeId() + ", skuId=" + request.skuId()
					+ ", 当前=" + current + ", delta=" + request.delta());
		}
		return repository.saveOrUpdateStock(request.storeId(), request.skuId(), target);
	}

}
