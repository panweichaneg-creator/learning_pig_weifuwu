package com.pig4cloud.pig.order.controller;

import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.security.annotation.HasPermission;
import com.pig4cloud.pig.order.dto.OrderDtos.OrderCreate;
import com.pig4cloud.pig.order.dto.OrderDtos.OrderUpdate;
import com.pig4cloud.pig.order.dto.OrderDtos.OrderView;
import com.pig4cloud.pig.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "订单示例", description = "演示订单的增删改查")
public class OrderController {

	private final OrderService orderService;

	@PostMapping
	@HasPermission("order:order:create")
	@Operation(summary = "创建订单")
	public R<Long> create(@Valid @RequestBody OrderCreate request) {
		return R.ok(orderService.create(request));
	}

	@GetMapping
	@HasPermission("order:order:query")
	@Operation(summary = "查询订单列表")
	public R<List<OrderView>> list() {
		return R.ok(orderService.list());
	}

	@GetMapping("/{id}")
	@HasPermission("order:order:query")
	@Operation(summary = "查询订单详情")
	public R<OrderView> get(@PathVariable Long id) {
		return R.ok(orderService.get(id));
	}

	@PutMapping("/{id}")
	@HasPermission("order:order:update")
	@Operation(summary = "更新订单")
	public R<Void> update(@PathVariable Long id, @Valid @RequestBody OrderUpdate request) {
		orderService.update(id, request);
		return R.ok();
	}

	@DeleteMapping("/{id}")
	@HasPermission("order:order:delete")
	@Operation(summary = "删除订单")
	public R<Void> delete(@PathVariable Long id) {
		orderService.delete(id);
		return R.ok();
	}
}
