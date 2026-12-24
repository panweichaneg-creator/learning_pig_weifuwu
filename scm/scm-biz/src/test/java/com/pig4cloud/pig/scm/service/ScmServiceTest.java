package com.pig4cloud.pig.scm.service;

import com.pig4cloud.pig.scm.client.RemoteProdProductService;
import com.pig4cloud.pig.scm.client.RemoteStoreService;
import com.pig4cloud.pig.scm.model.CreatePurchaseOrderRequest;
import com.pig4cloud.pig.scm.model.CreateSupplierRequest;
import com.pig4cloud.pig.scm.model.PurchaseOrder;
import com.pig4cloud.pig.scm.model.PurchaseOrderStatus;
import com.pig4cloud.pig.scm.model.ReceiptRecord;
import com.pig4cloud.pig.scm.model.Supplier;
import com.pig4cloud.pig.scm.repository.InMemoryScmRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * ScmService 单元测试：不启动 Spring 上下文，直接 new service + repo；
 * Feign 客户端用 ObjectProvider 桩模拟"全 null 降级"与"可用"两种场景。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SCM 子系统需求说明
class ScmServiceTest {

	private InMemoryScmRepository repository;

	/** ObjectProvider 桩：available 为 false 时 getIfAvailable() 返回 null（模拟 Feign 降级）。 */
	private static <T> ObjectProvider<T> provider(T value) {
		return new ObjectProvider<>() {
			@Override
			public T getIfAvailable() {
				return value;
			}

			@Override
			public T getObject(Object... args) {
				if (value == null) {
					throw new IllegalStateException("not available");
				}
				return value;
			}
		};
	}

	private ScmService serviceWithoutFeign() {
		return new ScmService(repository, provider(null), provider(null));
	}

	private ScmService serviceWithStoreStub(Map<String, Object> store) {
		RemoteStoreService stub = new RemoteStoreService() {
			@Override
			public Map<String, Object> getStore(long id) {
				return store;
			}
		};
		return new ScmService(repository, provider(stub), provider(null));
	}

	private ScmService service;

	@BeforeEach
	void setUp() {
		repository = new InMemoryScmRepository();
		service = serviceWithStoreStub(Map.of());
	}

	private Supplier supplier(String code) {
		return service.createSupplier(new CreateSupplierRequest(code, "华东食品供应商", "张三", "13800000000"));
	}

	private PurchaseOrder createPo(long supplierId) {
		return service.createPurchaseOrder(new CreatePurchaseOrderRequest(supplierId,
				List.of(new CreatePurchaseOrderRequest.Item(9001L, "矿泉水550ml", 10, 120),
						new CreatePurchaseOrderRequest.Item(9002L, "饼干礼盒", 5, 3500))));
	}

	@Test
	void poNoFollowsPoDateSequenceFormat() {
		Supplier supplier = supplier("SUP001");
		PurchaseOrder po = createPo(supplier.id());
		assertTrue(po.poNo().matches("^PO\\d{8}\\d{4}$"), "poNo 格式应为 PO+yyyyMMdd+4位流水: " + po.poNo());
		assertEquals(1200 + 17500, po.totalAmount());

		PurchaseOrder second = createPo(supplier.id());
		assertTrue(second.poNo().startsWith(po.poNo().substring(0, 10)));
		assertTrue(Long.parseLong(second.poNo().substring(10)) > Long.parseLong(po.poNo().substring(10)));
	}

	@Test
	void newPurchaseOrderIsPending() {
		Supplier supplier = supplier("SUP002");
		PurchaseOrder po = createPo(supplier.id());
		assertEquals(PurchaseOrderStatus.PENDING, po.status());
		assertEquals(2, repository.findItemsByPo(po.id()).size());
	}

	@Test
	void pendingOrderCannotBeReceivedDirectly() {
		Supplier supplier = supplier("SUP003");
		PurchaseOrder po = createPo(supplier.id());
		assertThrows(IllegalStateException.class, () -> service.receive(po.id(), "验收员"));
	}

	@Test
	void approveThenReceiveFullChain() {
		Supplier supplier = supplier("SUP004");
		PurchaseOrder po = createPo(supplier.id());
		assertEquals(PurchaseOrderStatus.APPROVED, service.approve(po.id()).status());
		ReceiptRecord receipt = service.receive(po.id(), "验收员甲");
		assertNotNull(receipt.receivedAt());
		assertEquals("验收员甲", receipt.operator());
		assertEquals(PurchaseOrderStatus.RECEIVED, repository.findPurchaseOrder(po.id()).orElseThrow().status());
	}

	@Test
	void cancelledOrderCannotBeApproved() {
		Supplier supplier = supplier("SUP005");
		PurchaseOrder po = createPo(supplier.id());
		assertEquals(PurchaseOrderStatus.CANCELLED, service.cancel(po.id()).status());
		assertThrows(IllegalStateException.class, () -> service.approve(po.id()));
	}

	@Test
	void approvedOrderCannotBeCancelled() {
		Supplier supplier = supplier("SUP006");
		PurchaseOrder po = createPo(supplier.id());
		service.approve(po.id());
		assertThrows(IllegalStateException.class, () -> service.cancel(po.id()));
	}

	@Test
	void feignAllNullDegradesGracefully() {
		ScmService service = serviceWithoutFeign();
		Supplier supplier = service.createSupplier(new CreateSupplierRequest("SUP007", "降级供应商", "李四", "139"));

		Object result = service.remoteStore(1);
		assertTrue(result instanceof Map<?, ?> map && Boolean.TRUE.equals(map.get("degraded")),
				"Feign 不可用时应返回降级提示而不是抛异常");

		// 本地流程（创建/审批/收货）在 Feign 全 null 时不受影响
		PurchaseOrder po = service.createPurchaseOrder(new CreatePurchaseOrderRequest(supplier.id(),
				List.of(new CreatePurchaseOrderRequest.Item(1L, "商品", 2, 500))));
		service.approve(po.id());
		assertNotNull(service.receive(po.id(), "验收员乙"));
	}

	@Test
	void duplicateSupplierCodeAndEmptyItemsRejected() {
		ScmService service = serviceWithoutFeign();
		service.createSupplier(new CreateSupplierRequest("SUP008", "供应商A", null, null));
		assertThrows(IllegalArgumentException.class,
				() -> service.createSupplier(new CreateSupplierRequest("SUP008", "重复编码", null, null)));
		assertThrows(IllegalArgumentException.class, () -> service.createPurchaseOrder(
				new CreatePurchaseOrderRequest(1L, List.of())));
	}

	@Test
	void listPurchaseOrdersFiltersBySupplierAndStatus() {
		Supplier s1 = supplier("SUP010");
		Supplier s2 = supplier("SUP011");
		PurchaseOrder po1 = createPo(s1.id());
		PurchaseOrder po2 = createPo(s2.id());
		serviceWithoutFeign().approve(po1.id());

		assertEquals(1, service.listPurchaseOrders(s1.id(), null).size());
		assertEquals(1, service.listPurchaseOrders(null, PurchaseOrderStatus.APPROVED).size());
		assertEquals(2, service.listPurchaseOrders(null, null).size());
		assertEquals(po2.id(), service.listPurchaseOrders(s2.id(), PurchaseOrderStatus.PENDING).get(0).id());
	}

}
