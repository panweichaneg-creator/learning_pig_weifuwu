package com.pig4cloud.pig.order.repository;

import com.pig4cloud.pig.order.model.Order;
import com.pig4cloud.pig.order.model.OrderItem;
import com.pig4cloud.pig.order.model.OrderStatus;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存仓储：订单与明细。演示用，重启即清空。
 * 订单号规则：ORD + yyyyMMdd + 6位流水（如 ORD20261220000001）。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 ORDER/MEMBER 子系统需求说明
@Repository
public class InMemoryOrderRepository {

	private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

	private final AtomicLong orderIdSeq = new AtomicLong();

	private final AtomicLong orderNoSeq = new AtomicLong();

	private final AtomicLong itemIdSeq = new AtomicLong();

	private final Map<Long, Order> orders = new ConcurrentHashMap<>();

	private final Map<Long, List<OrderItem>> items = new ConcurrentHashMap<>();

	public Order insert(long userId, long totalAmount, Long couponId) {
		long id = orderIdSeq.incrementAndGet();
		String orderNo = "ORD" + LocalDate.now().format(DAY) + String.format("%06d", orderNoSeq.incrementAndGet());
		Order order = new Order(id, orderNo, userId, OrderStatus.PENDING_PAYMENT, totalAmount, couponId, Instant.now());
		orders.put(id, order);
		return order;
	}

	public Optional<Order> findById(long id) {
		return Optional.ofNullable(orders.get(id));
	}

	public List<Order> findByUserId(long userId) {
		return orders.values().stream().filter(order -> order.userId() == userId)
				.sorted(Comparator.comparingLong(Order::id)).toList();
	}

	public Order updateStatus(long id, OrderStatus status) {
		Order order = orders.get(id);
		if (order == null) {
			throw new IllegalArgumentException("订单不存在: " + id);
		}
		Order updated = new Order(order.id(), order.orderNo(), order.userId(), status, order.totalAmount(),
				order.couponId(), order.createdAt());
		orders.put(id, updated);
		return updated;
	}

	public OrderItem insertItem(long orderId, String skuId, String productName, long price, int quantity) {
		OrderItem item = new OrderItem(itemIdSeq.incrementAndGet(), orderId, skuId, productName, price, quantity);
		items.computeIfAbsent(orderId, key -> new java.util.concurrent.CopyOnWriteArrayList<>()).add(item);
		return item;
	}

	public List<OrderItem> findItems(long orderId) {
		return items.getOrDefault(orderId, List.of());
	}

}