package com.pig4cloud.pig.order.api;

import com.pig4cloud.pig.order.model.CreateOrderRequest;
import com.pig4cloud.pig.order.model.Order;
import com.pig4cloud.pig.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 订单交易 REST 接口：下单、查询、状态流转（支付/发货/收货/取消）。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 ORDER/MEMBER 子系统需求说明
@RestController
@RequestMapping("/order")
@Tag(name = "订单交易", description = "下单、状态机流转：待支付→已支付→已发货→已完成")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping("/orders")
	@Operation(summary = "创建订单（锁库存/核销券为可选依赖，降级不阻塞）")
	public Order createOrder(@Valid @RequestBody CreateOrderRequest request) {
		return orderService.createOrder(request);
	}

	@GetMapping("/orders")
	@Operation(summary = "按 userId 查订单列表")
	public List<Order> listOrders(@RequestParam long userId) {
		return orderService.listByUserId(userId);
	}

	@GetMapping("/orders/{id}")
	@Operation(summary = "查订单详情（含明细行）")
	public Object getOrder(@PathVariable long id) {
		Order order = orderService.getById(id);
		return java.util.Map.of("order", order, "items", orderService.getItems(id));
	}

	@PostMapping("/orders/{id}/pay")
	@Operation(summary = "支付（模拟回调）：PENDING_PAYMENT → PAID")
	public Order pay(@PathVariable long id) {
		return orderService.pay(id);
	}

	@PostMapping("/orders/{id}/ship")
	@Operation(summary = "发货：PAID → SHIPPED")
	public Order ship(@PathVariable long id) {
		return orderService.ship(id);
	}

	@PostMapping("/orders/{id}/complete")
	@Operation(summary = "确认收货：SHIPPED → COMPLETED")
	public Order complete(@PathVariable long id) {
		return orderService.complete(id);
	}

	@PostMapping("/orders/{id}/cancel")
	@Operation(summary = "取消订单：仅待支付可取消，取消时解锁库存（可选）")
	public Order cancel(@PathVariable long id) {
		return orderService.cancel(id);
	}

	@GetMapping("/health")
	@Operation(summary = "健康检查")
	public String health() {
		return "ok";
	}

}