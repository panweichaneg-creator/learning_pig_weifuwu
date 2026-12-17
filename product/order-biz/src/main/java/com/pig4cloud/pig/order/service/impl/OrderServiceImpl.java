package com.pig4cloud.pig.order.service.impl;

import com.pig4cloud.pig.order.dto.OrderDtos.OrderCreate;
import com.pig4cloud.pig.order.dto.OrderDtos.OrderUpdate;
import com.pig4cloud.pig.order.dto.OrderDtos.OrderView;
import com.pig4cloud.pig.order.entity.OrderEntity;
import com.pig4cloud.pig.order.enums.OrderStatus;
import com.pig4cloud.pig.order.repository.OrderRepository;
import com.pig4cloud.pig.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

	private final OrderRepository orderRepository;

	@Override
	@Transactional
	public Long create(OrderCreate request) {
		String orderNo = request.orderNo().trim();
		if (orderRepository.existsByOrderNo(orderNo)) {
			throw new IllegalArgumentException("订单号已存在");
		}

		OrderEntity order = new OrderEntity();
		order.setOrderNo(orderNo);
		order.setCustomerName(request.customerName().trim());
		order.setTotalAmount(request.totalAmount());
		order.setStatus(OrderStatus.NEW);
		return orderRepository.save(order).getId();
	}

	@Override
	@Transactional(readOnly = true)
	public List<OrderView> list() {
		return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream().map(this::toView).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public OrderView get(Long id) {
		return toView(findOrder(id));
	}

	@Override
	@Transactional
	public void update(Long id, OrderUpdate request) {
		OrderEntity order = findOrder(id);
		String orderNo = request.orderNo().trim();
		if (!order.getOrderNo().equalsIgnoreCase(orderNo) && orderRepository.existsByOrderNo(orderNo)) {
			throw new IllegalArgumentException("订单号已存在");
		}
		order.setOrderNo(orderNo);
		order.setCustomerName(request.customerName().trim());
		order.setTotalAmount(request.totalAmount());
		order.setStatus(request.status());
		orderRepository.save(order);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		orderRepository.delete(findOrder(id));
	}

	private OrderEntity findOrder(Long id) {
		return orderRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("订单不存在"));
	}

	private OrderView toView(OrderEntity order) {
		return new OrderView(order.getId(), order.getOrderNo(), order.getCustomerName(), order.getTotalAmount(),
				order.getStatus());
	}
}
