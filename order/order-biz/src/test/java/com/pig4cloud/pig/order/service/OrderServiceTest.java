package com.pig4cloud.pig.order.service;

import com.pig4cloud.pig.order.client.RemoteInvStockService;
import com.pig4cloud.pig.order.client.RemoteMemberService;
import com.pig4cloud.pig.order.client.RemoteMktCouponService;
import com.pig4cloud.pig.order.model.CreateOrderRequest;
import com.pig4cloud.pig.order.model.Order;
import com.pig4cloud.pig.order.model.OrderStatus;
import com.pig4cloud.pig.order.repository.InMemoryOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * ORDER 单元测试：不启动 Spring 上下文，直接 new service + repository。
 * ObjectProvider 传空实现模拟"三个 Feign 客户端全部不可用"，验证核心链路可独立跑通；
 * 另用桩客户端验证 Feign 可用时的调用顺序（锁库存 → 核销券）。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 ORDER/MEMBER 子系统需求说明
class OrderServiceTest {

	private InMemoryOrderRepository repository;

	@BeforeEach
	void setUp() {
		repository = new InMemoryOrderRepository();
	}

	/** 空 ObjectProvider：getIfAvailable() 返回 null，模拟三个 Feign 客户端全部缺失。 */
	private static <T> ObjectProvider<T> emptyProvider() {
		return new ObjectProvider<>() {
			@Override
			public T getObject(Object... args) {
				return null;
			}

			@Override
			public T getIfAvailable() {
				return null;
			}

			@Override
			public T getIfUnique() {
				return null;
			}
		};
	}

	private OrderService degradedService() {
		return new OrderService(repository, emptyProvider(), emptyProvider(), emptyProvider());
	}

	private static CreateOrderRequest.OrderItemForm item(String skuId, long price, int quantity) {
		return new CreateOrderRequest.OrderItemForm(skuId, price, quantity, null);
	}

	@Test
	void createOrderStartsPendingPaymentWithGeneratedNo() {
		OrderService service = degradedService();
		Order order = service.createOrder(new CreateOrderRequest(1L,
				List.of(item("SKU-1", 5000, 2), item("SKU-2", 1500, 1)), null));

		assertEquals(OrderStatus.PENDING_PAYMENT, order.status());
		assertEquals(11500, order.totalAmount());
		assertTrue(order.orderNo().startsWith("ORD"));
		assertEquals(17, order.orderNo().length()); // ORD + yyyyMMdd(8) + 6位流水
		assertNotNull(repository.findItems(order.id()));
		assertEquals(2, repository.findItems(order.id()).size());
	}

	@Test
	void createOrderRejectsEmptyItems() {
		OrderService service = degradedService();
		assertThrows(BusinessException.class, () -> service.createOrder(new CreateOrderRequest(1L, List.of(), null)));
	}

	@Test
	void illegalTransitionsThrow() {
		OrderService service = degradedService();
		Order order = service.createOrder(new CreateOrderRequest(2L, List.of(item("SKU-1", 100, 1)), null));

		// PENDING_PAYMENT 直接 ship：非法
		assertThrows(BusinessException.class, () -> service.ship(order.id()));
		// PENDING_PAYMENT 直接 complete：非法
		assertThrows(BusinessException.class, () -> service.complete(order.id()));
		// 状态保持 PENDING_PAYMENT
		assertEquals(OrderStatus.PENDING_PAYMENT, service.getById(order.id()).status());
	}

	@Test
	void payShipCompleteHappyPath() {
		OrderService service = degradedService();
		Order order = service.createOrder(new CreateOrderRequest(3L, List.of(item("SKU-1", 8800, 1)), null));

		assertEquals(OrderStatus.PAID, service.pay(order.id()).status());
		assertEquals(OrderStatus.SHIPPED, service.ship(order.id()).status());
		assertEquals(OrderStatus.COMPLETED, service.complete(order.id()).status());

		// 终态不可再流转
		assertThrows(BusinessException.class, () -> service.pay(order.id()));
	}

	@Test
	void cancelledOrderCannotBePaid() {
		OrderService service = degradedService();
		Order order = service.createOrder(new CreateOrderRequest(4L, List.of(item("SKU-1", 100, 1)), null));

		assertEquals(OrderStatus.CANCELLED, service.cancel(order.id()).status());
		assertThrows(BusinessException.class, () -> service.pay(order.id()));
		// 已取消不可再次取消
		assertThrows(BusinessException.class, () -> service.cancel(order.id()));
	}

	@Test
	void degradedModeWorksWithoutAnyFeignClient() {
		OrderService service = degradedService();
		// 全 null 降级：创建 → 支付 → 发货 → 完成 全程不报错
		Order order = service.createOrder(new CreateOrderRequest(5L, List.of(item("SKU-A", 200, 3)), 99L));
		service.pay(order.id());
		service.ship(order.id());
		assertEquals(OrderStatus.COMPLETED, service.complete(order.id()).status());

		Map<String, Object> degraded = service.fetchRemoteMemberProfile(5L);
		assertEquals(true, degraded.get("degraded"));
	}

	@Test
	void feignClientsInvokedWhenAvailable() {
		List<String> calls = new ArrayList<>();
		RemoteInvStockService invStub = new RemoteInvStockService() {
			@Override
			public Map<String, Object> lockStock(Map<String, Object> body) {
				calls.add("lock:" + body.get("skuId") + ":" + body.get("quantity"));
				return Map.of("locked", true);
			}

			@Override
			public Map<String, Object> unlockStock(Map<String, Object> body) {
				calls.add("unlock:" + body.get("skuId") + ":" + body.get("quantity"));
				return Map.of();
			}
		};
		RemoteMktCouponService mktStub = new RemoteMktCouponService() {
			@Override
			public Map<String, Object> useCoupon(long couponId) {
				calls.add("coupon:" + couponId);
				return Map.of("used", true);
			}
		};
		OrderService service = new OrderService(repository, emptyProvider(), staticProvider(invStub),
				staticProvider(mktStub));

		service.createOrder(new CreateOrderRequest(6L, List.of(item("SKU-X", 1000, 2)), 7L));
		assertEquals(List.of("lock:SKU-X:2", "coupon:7"), calls);
	}

	/** 固定返回值的 ObjectProvider（模拟 Feign 客户端已注册）。 */
	private static <T> ObjectProvider<T> staticProvider(T instance) {
		return new ObjectProvider<>() {
			@Override
			public T getObject(Object... args) {
				return instance;
			}

			@Override
			public T getIfAvailable() {
				return instance;
			}

			@Override
			public T getIfUnique() {
				return instance;
			}
		};
	}

	@Test
	void cancelUnlocksStockViaFeign() {
		List<String> calls = new ArrayList<>();
		RemoteInvStockService invStub = new RemoteInvStockService() {
			@Override
			public Map<String, Object> lockStock(Map<String, Object> body) {
				calls.add("lock:" + body.get("skuId") + ":" + body.get("quantity"));
				return Map.of();
			}

			@Override
			public Map<String, Object> unlockStock(Map<String, Object> body) {
				calls.add("unlock:" + body.get("skuId") + ":" + body.get("quantity"));
				return Map.of();
			}
		};
		OrderService service = new OrderService(repository, emptyProvider(), staticProvider(invStub), emptyProvider());

		Order order = service.createOrder(new CreateOrderRequest(7L, List.of(item("SKU-Y", 300, 2)), null));
		service.cancel(order.id());
		assertEquals(List.of("lock:SKU-Y:2", "unlock:SKU-Y:2"), calls);
	}

	@Test
	void listOrdersByUserId() {
		OrderService service = degradedService();
		service.createOrder(new CreateOrderRequest(8L, List.of(item("SKU-1", 100, 1)), null));
		service.createOrder(new CreateOrderRequest(8L, List.of(item("SKU-2", 200, 1)), null));
		service.createOrder(new CreateOrderRequest(9L, List.of(item("SKU-3", 300, 1)), null));

		assertEquals(2, service.listByUserId(8L).size());
		assertEquals(1, service.listByUserId(9L).size());
	}

}