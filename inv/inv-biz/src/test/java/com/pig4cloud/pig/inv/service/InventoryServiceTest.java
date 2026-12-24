package com.pig4cloud.pig.inv.service;

import com.pig4cloud.pig.inv.model.BusinessException;
import com.pig4cloud.pig.inv.model.Inventory;
import com.pig4cloud.pig.inv.model.StockOperationRequest;
import com.pig4cloud.pig.inv.model.StockRecordType;
import com.pig4cloud.pig.inv.repository.InMemoryInvRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 库存核心服务单元测试：不启动 Spring 上下文，直接 new service + repo。
 */
class InventoryServiceTest {

	private final InMemoryInvRepository repository = new InMemoryInvRepository();

	/** PROD Feign 客户端不存在时的 ObjectProvider（getIfAvailable 返回 null，触发降级）。 */
	private static ObjectProvider<com.pig4cloud.pig.inv.client.RemoteProdProductService> nullProvider() {
		return new ObjectProvider<>() {
			@Override
			public com.pig4cloud.pig.inv.client.RemoteProdProductService getObject() {
				return null;
			}

			@Override
			public com.pig4cloud.pig.inv.client.RemoteProdProductService getObject(Object... args) {
				return null;
			}

			@Override
			public com.pig4cloud.pig.inv.client.RemoteProdProductService getIfAvailable() {
				return null;
			}

			@Override
			public com.pig4cloud.pig.inv.client.RemoteProdProductService getIfUnique() {
				return null;
			}
		};
	}

	private InventoryService newService() {
		return new InventoryService(repository, nullProvider());
	}

	/** 固定返回商品 JSON 的 Feign 桩，避免测试依赖 PROD 服务。 */
	private InventoryService serviceWithProdStub(boolean productExists) {
		com.pig4cloud.pig.inv.client.RemoteProdProductService stub = new com.pig4cloud.pig.inv.client.RemoteProdProductService() {
			@Override
			public Map<String, Object> getProduct(long id) {
				return productExists ? Map.of("id", id, "name", "智能保温杯", "status", "PUBLISHED") : Map.of();
			}
		};
		ObjectProvider<com.pig4cloud.pig.inv.client.RemoteProdProductService> provider = new ObjectProvider<>() {
			@Override
			public com.pig4cloud.pig.inv.client.RemoteProdProductService getObject() {
				return stub;
			}

			@Override
			public com.pig4cloud.pig.inv.client.RemoteProdProductService getObject(Object... args) {
				return stub;
			}

			@Override
			public com.pig4cloud.pig.inv.client.RemoteProdProductService getIfAvailable() {
				return stub;
			}

			@Override
			public com.pig4cloud.pig.inv.client.RemoteProdProductService getIfUnique() {
				return stub;
			}
		};
		return new InventoryService(repository, provider);
	}

	@Test
	void increaseCreatesInventoryAndRecord() {
		Inventory inventory = newService().increase(new StockOperationRequest(100L, 50, "首批采购入库"));

		assertEquals(50, inventory.quantity());
		assertEquals(0, inventory.lockedQuantity());
		assertEquals(1, repository.findRecordsBySkuId(100L).size());
		assertEquals(StockRecordType.IN, repository.findRecordsBySkuId(100L).get(0).type());
	}

	@Test
	void decreaseInsufficientStockThrows() {
		InventoryService service = newService();
		service.increase(new StockOperationRequest(100L, 10, "入库"));

		assertThrows(BusinessException.class, () -> service.decrease(new StockOperationRequest(100L, 11, "超量出库")));
		assertEquals(10, service.queryStock(100L).quantity(), "失败出库不应改变库存");
	}

	@Test
	void lockThenUnlockRestoresQuantity() {
		InventoryService service = newService();
		service.increase(new StockOperationRequest(200L, 30, "入库"));

		Inventory locked = service.lock(new StockOperationRequest(200L, 10, "下单预占"));
		assertEquals(10, locked.lockedQuantity());
		assertEquals(20, locked.availableQuantity());

		Inventory unlocked = service.unlock(new StockOperationRequest(200L, 10, "订单取消"));
		assertEquals(0, unlocked.lockedQuantity());
		assertEquals(30, unlocked.quantity(), "解锁后总库存不变，可用库存恢复");
	}

	@Test
	void lockBeyondAvailableThrows() {
		InventoryService service = newService();
		service.increase(new StockOperationRequest(300L, 5, "入库"));
		assertThrows(BusinessException.class, () -> service.lock(new StockOperationRequest(300L, 6, "超量预占")));
	}

	@Test
	void ledgerRecordsAppendInOrder() {
		InventoryService service = newService();
		service.increase(new StockOperationRequest(400L, 20, "入库"));
		service.decrease(new StockOperationRequest(400L, 5, "销售出库"));
		service.lock(new StockOperationRequest(400L, 3, "预占"));
		service.unlock(new StockOperationRequest(400L, 3, "释放"));

		List<com.pig4cloud.pig.inv.model.StockRecord> records = service.listRecords(400L);
		assertEquals(4, records.size());
		assertEquals(StockRecordType.IN, records.get(0).type());
		assertEquals(StockRecordType.OUT, records.get(1).type());
		assertEquals(StockRecordType.LOCK, records.get(2).type());
		assertEquals(StockRecordType.UNLOCK, records.get(3).type());
	}

	@Test
	void missingInventoryThrows() {
		InventoryService service = newService();
		assertThrows(BusinessException.class, () -> service.queryStock(999L));
		assertThrows(BusinessException.class, () -> service.decrease(new StockOperationRequest(999L, 1, "无库存出库")));
	}

	@Test
	void nullFeignDegradesWithoutError() {
		// Feign 为 null（ObjectProvider 无 Bean）：出入库照常，不报 NPE
		InventoryService service = newService();
		service.increase(new StockOperationRequest(500L, 8, "入库"));
		// decrease 返回扣减后的库存快照：8 - 3 = 5
		assertEquals(5, service.decrease(new StockOperationRequest(500L, 3, "出库")).quantity());

		Map<String, Object> probe = service.remoteProductProbe(1L);
		assertFalse((Boolean) probe.get("reachable"));
		assertTrue(probe.containsKey("message"));
	}

	@Test
	void prodStubRejectsUnknownProduct() {
		InventoryService service = serviceWithProdStub(false);
		assertThrows(BusinessException.class, () -> service.increase(new StockOperationRequest(600L, 10, "入库")));
	}

	@Test
	void prodStubAllowsExistingProduct() {
		InventoryService service = serviceWithProdStub(true);
		assertEquals(10, service.increase(new StockOperationRequest(700L, 10, "入库")).quantity());
	}

	@Test
	void lowStockAlertFiltersByThreshold() {
		InventoryService service = newService();
		service.increase(new StockOperationRequest(800L, 5, "少量入库"));
		service.increase(new StockOperationRequest(801L, 100, "大量入库"));

		List<Inventory> alerts = service.lowStock(10);
		assertEquals(1, alerts.size());
		assertEquals(800L, alerts.get(0).skuId());
	}

}