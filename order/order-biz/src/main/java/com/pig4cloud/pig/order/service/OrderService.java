package com.pig4cloud.pig.order.service;

import com.pig4cloud.pig.order.client.RemoteInvStockService;
import com.pig4cloud.pig.order.client.RemoteMemberService;
import com.pig4cloud.pig.order.client.RemoteMktCouponService;
import com.pig4cloud.pig.order.model.CreateOrderRequest;
import com.pig4cloud.pig.order.model.Order;
import com.pig4cloud.pig.order.model.OrderItem;
import com.pig4cloud.pig.order.model.OrderStatus;
import com.pig4cloud.pig.order.repository.InMemoryOrderRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 订单核心服务：创建（校验→锁库存→算总额→核销券）、状态机流转（支付/发货/收货/取消）。
 * MEMBER/INV/MKT 三个 Feign 客户端均为可选依赖（ObjectProvider），任一不可达时降级跳过，
 * 核心下单链路不依赖外部服务也能跑通。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 ORDER/MEMBER 子系统需求说明
@Service
public class OrderService {

	private final InMemoryOrderRepository repository;

	/** MEMBER Feign 客户端可能不存在（未启用/不可达），用 ObjectProvider 延迟获取，null 即降级。 */
	private final ObjectProvider<RemoteMemberService> memberProvider;

	private final ObjectProvider<RemoteInvStockService> invProvider;

	private final ObjectProvider<RemoteMktCouponService> mktProvider;

	public OrderService(InMemoryOrderRepository repository, ObjectProvider<RemoteMemberService> memberProvider,
			ObjectProvider<RemoteInvStockService> invProvider, ObjectProvider<RemoteMktCouponService> mktProvider) {
		this.repository = repository;
		this.memberProvider = memberProvider;
		this.invProvider = invProvider;
		this.mktProvider = mktProvider;
	}

	/** 创建订单：校验 items → 锁库存（可选）→ 算总额 → 核销券（可选）→ 保存 PENDING_PAYMENT。 */
	public Order createOrder(CreateOrderRequest request) {
		if (request.items() == null || request.items().isEmpty()) {
			throw new BusinessException("订单明细不能为空");
		}

		// 1. 锁库存（INV 可选；不可达时跳过，核心链路继续）
		lockStockSafely(request);

		// 2. 计算总额
		long total = request.items().stream()
				.mapToLong(item -> item.price() * (long) item.quantity())
				.sum();
		if (total < 0) {
			throw new BusinessException("订单金额计算异常: " + total);
		}

		// 3. 用券核销（MKT 可选；不可达时跳过）
		useCouponSafely(request.couponId());

		// 4. 保存订单与明细
		Order order = repository.insert(request.userId(), total, request.couponId());
		for (CreateOrderRequest.OrderItemForm form : request.items()) {
			repository.insertItem(order.id(), form.skuId(),
					form.productName() == null ? form.skuId() : form.productName(), form.price(), form.quantity());
		}
		return order;
	}

	public Order getById(long id) {
		return repository.findById(id).orElseThrow(() -> new BusinessException("订单不存在: " + id));
	}

	public List<Order> listByUserId(long userId) {
		return repository.findByUserId(userId);
	}

	public List<OrderItem> getItems(long orderId) {
		getById(orderId);
		return repository.findItems(orderId);
	}

	/** 支付：PENDING_PAYMENT → PAID（模拟支付回调）。 */
	public Order pay(long id) {
		return transit(id, OrderStatus.PENDING_PAYMENT, OrderStatus.PAID, "支付");
	}

	/** 发货：PAID → SHIPPED。 */
	public Order ship(long id) {
		return transit(id, OrderStatus.PAID, OrderStatus.SHIPPED, "发货");
	}

	/** 确认收货：SHIPPED → COMPLETED。 */
	public Order complete(long id) {
		return transit(id, OrderStatus.SHIPPED, OrderStatus.COMPLETED, "确认收货");
	}

	/** 取消：仅 PENDING_PAYMENT 可取消；取消时尝试解锁库存（INV 可选）。 */
	public Order cancel(long id) {
		Order order = getById(id);
		if (order.status() != OrderStatus.PENDING_PAYMENT) {
			throw new BusinessException(String.format("订单当前状态[%s]不可取消，仅待支付订单可取消",
					order.status().getLabel()));
		}
		unlockStockSafely(order);
		return repository.updateStatus(id, OrderStatus.CANCELLED);
	}

	/** Feign 连通性演示：读 MEMBER 档案；MEMBER 不可达时返回降级说明。 */
	public Map<String, Object> fetchRemoteMemberProfile(long userId) {
		RemoteMemberService client = memberProvider.getIfAvailable();
		if (client == null) {
			return Map.of("degraded", true, "message", "MEMBER 客户端不可用（未配置 member-biz.url 或服务发现未启用）");
		}
		return client.getProfileByUserId(userId);
	}

	private Order transit(long id, OrderStatus expected, OrderStatus target, String action) {
		Order order = getById(id);
		if (order.status() != expected) {
			throw new BusinessException(String.format("订单当前状态[%s]不能执行[%s]，期望状态[%s]", order.status().getLabel(),
					action, expected.getLabel()));
		}
		return repository.updateStatus(id, target);
	}

	private void lockStockSafely(CreateOrderRequest request) {
		RemoteInvStockService client = invProvider.getIfAvailable();
		if (client == null) {
			return;
		}
		for (CreateOrderRequest.OrderItemForm item : request.items()) {
			client.lockStock(Map.of("skuId", item.skuId(), "quantity", item.quantity()));
		}
	}

	private void unlockStockSafely(Order order) {
		RemoteInvStockService client = invProvider.getIfAvailable();
		if (client == null) {
			return;
		}
		for (OrderItem item : repository.findItems(order.id())) {
			client.unlockStock(Map.of("skuId", item.skuId(), "quantity", item.quantity()));
		}
	}

	private void useCouponSafely(Long couponId) {
		if (couponId == null) {
			return;
		}
		RemoteMktCouponService client = mktProvider.getIfAvailable();
		if (client == null) {
			return;
		}
		client.useCoupon(couponId);
	}

}