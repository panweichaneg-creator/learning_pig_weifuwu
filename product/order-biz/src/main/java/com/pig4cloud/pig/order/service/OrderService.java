package com.pig4cloud.pig.order.service;

import com.pig4cloud.pig.order.dto.OrderDtos.OrderCreate;
import com.pig4cloud.pig.order.dto.OrderDtos.OrderUpdate;
import com.pig4cloud.pig.order.dto.OrderDtos.OrderView;

import java.util.List;

public interface OrderService {

	Long create(OrderCreate request);

	List<OrderView> list();

	OrderView get(Long id);

	void update(Long id, OrderUpdate request);

	void delete(Long id);
}
