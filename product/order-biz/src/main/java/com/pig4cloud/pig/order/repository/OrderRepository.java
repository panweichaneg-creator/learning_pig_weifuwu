package com.pig4cloud.pig.order.repository;

import com.pig4cloud.pig.order.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

	boolean existsByOrderNo(String orderNo);
}
