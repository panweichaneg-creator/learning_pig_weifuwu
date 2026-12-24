package com.pig4cloud.pig.inv;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * INV 库存管控服务启动类（组员B）。
 * Feign 调用 PROD 校验商品存在性；PROD 不可达时出入库仍可执行（降级见 README）。
 */
@SpringBootApplication
@EnableFeignClients(basePackages = "com.pig4cloud.pig.inv.client")
public class InvApplication {

	public static void main(String[] args) {
		SpringApplication.run(InvApplication.class, args);
	}

}