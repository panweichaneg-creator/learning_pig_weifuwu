package com.pig4cloud.pig.inv.service;

import com.pig4cloud.pig.inv.client.RemoteProdProductService;
import com.pig4cloud.pig.inv.model.BusinessException;
import com.pig4cloud.pig.inv.model.Inventory;
import com.pig4cloud.pig.inv.model.StockOperationRequest;
import com.pig4cloud.pig.inv.model.StockRecord;
import com.pig4cloud.pig.inv.model.StockRecordType;
import com.pig4cloud.pig.inv.repository.InMemoryInvRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 库存核心服务：入库/出库/锁定/解锁 + 台账流水 + 低库存预警。
 * RemoteProdProductService 为可选注入（ObjectProvider）：PROD 不可达时降级跳过商品存在性校验；
 * 演示版 skuId 即 PROD 的 SKU id，通过 Feign 查询其所属商品是否存在。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 PROD/INV 子系统需求说明
@Service
public class InventoryService {

	private final InMemoryInvRepository repository;

	/** PROD Feign 客户端可能不存在（未启用/不可达），用 ObjectProvider 延迟获取，允许 null 降级。 */
	private final ObjectProvider<RemoteProdProductService> prodProductProvider;

	public InventoryService(InMemoryInvRepository repository,
			ObjectProvider<RemoteProdProductService> prodProductProvider) {
		this.repository = repository;
		this.prodProductProvider = prodProductProvider;
	}

	/** 入库：追加 IN 台账；skuId 首次出现时自动建档。 */
	public Inventory increase(StockOperationRequest request) {
		assertProdReachable(request.skuId());
		Inventory inventory = repository.increase(request.skuId(), request.quantity());
		repository.addRecord(request.skuId(), StockRecordType.IN, request.quantity(), request.reason());
		return inventory;
	}

	/** 出库：校验可用库存（quantity-lockedQuantity）足够，扣减不得为负。 */
	public Inventory decrease(StockOperationRequest request) {
		assertProdReachable(request.skuId());
		requireInventory(request.skuId());
		try {
			Inventory inventory = repository.deduct(request.skuId(), request.quantity(), false);
			repository.addRecord(request.skuId(), StockRecordType.OUT, request.quantity(), request.reason());
			return inventory;
		}
		catch (IllegalStateException e) {
			throw new BusinessException(e.getMessage());
		}
	}

	/** 锁定：下单预占，lockedQuantity 增加、可用库存减少。 */
	public Inventory lock(StockOperationRequest request) {
		assertProdReachable(request.skuId());
		requireInventory(request.skuId());
		try {
			Inventory inventory = repository.deduct(request.skuId(), request.quantity(), true);
			repository.addRecord(request.skuId(), StockRecordType.LOCK, request.quantity(), request.reason());
			return inventory;
		}
		catch (IllegalStateException e) {
			throw new BusinessException(e.getMessage());
		}
	}

	/** 解锁：订单取消/超时释放预占，lockedQuantity 减少。 */
	public Inventory unlock(StockOperationRequest request) {
		assertProdReachable(request.skuId());
		requireInventory(request.skuId());
		try {
			Inventory inventory = repository.unlock(request.skuId(), request.quantity());
			repository.addRecord(request.skuId(), StockRecordType.UNLOCK, request.quantity(), request.reason());
			return inventory;
		}
		catch (IllegalStateException e) {
			throw new BusinessException(e.getMessage());
		}
	}

	public Inventory queryStock(long skuId) {
		return repository.findInventory(skuId).orElseThrow(() -> new BusinessException("库存记录不存在: skuId=" + skuId));
	}

	public List<StockRecord> listRecords(long skuId) {
		return repository.findRecordsBySkuId(skuId);
	}

	/** 低库存预警：可用库存 ≤ threshold 的记录（threshold 默认 10）。 */
	public List<Inventory> lowStock(long threshold) {
		return repository.findAllInventories().stream().filter(inv -> inv.availableQuantity() <= threshold).toList();
	}

	private void requireInventory(long skuId) {
		repository.findInventory(skuId).orElseThrow(() -> new BusinessException("库存记录不存在: skuId=" + skuId));
	}

	/** Feign 连通性演示：查 PROD 商品，PROD 不可达时返回降级标记而不报错。 */
	public Map<String, Object> remoteProductProbe(long productId) {
		RemoteProdProductService client = prodProductProvider == null ? null : prodProductProvider.getIfAvailable();
		if (client == null) {
			return Map.of("productId", productId, "reachable", false, "message", "PROD Feign 客户端不可用（降级）");
		}
		try {
			Map<String, Object> product = client.getProduct(productId);
			return Map.of("productId", productId, "reachable", true, "product", product == null ? Map.of() : product);
		}
		catch (RuntimeException e) {
			return Map.of("productId", productId, "reachable", false, "message", "PROD 不可达: " + e.getMessage());
		}
	}

	/** PROD 可达时校验商品存在（skuId 语义上对应 PROD SKU，演示版直接按商品 id 探测）。 */
	private void assertProdReachable(long skuId) {
		RemoteProdProductService client = prodProductProvider == null ? null : prodProductProvider.getIfAvailable();
		if (client == null) {
			return;
		}
		Map<String, Object> product;
		try {
			product = client.getProduct(skuId);
		}
		catch (RuntimeException e) {
			// PROD 不可达：降级放行（课程演示边界，见 README）
			return;
		}
		if (product == null || product.isEmpty()) {
			throw new BusinessException("PROD 中不存在对应商品，禁止操作库存: skuId=" + skuId);
		}
	}

}