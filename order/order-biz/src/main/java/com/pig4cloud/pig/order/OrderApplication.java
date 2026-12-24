package com.pig4cloud.pig.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * ORDER 订单交易服务启动类（组员C）。
 * Feign 可选：MEMBER/INV/MKT 任一不可达时，下单核心链路仍可运行（ObjectProvider 降级为 null）。
 */
@SpringBootApplication
@EnableFeignClients(basePackages = "com.pig4cloud.pig.order.client")
public class OrderApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderApplication.class, args);
	}

}