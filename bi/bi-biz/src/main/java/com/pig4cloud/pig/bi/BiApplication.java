package com.pig4cloud.pig.bi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * BI 商务智能服务启动类（组员A）。
 * Feign 可选：SYS 不可达时 BI 的 KPI/报表逻辑仍可独立运行。
 */
@SpringBootApplication
@EnableFeignClients(basePackages = "com.pig4cloud.pig.bi.client")
public class BiApplication {

	public static void main(String[] args) {
		SpringApplication.run(BiApplication.class, args);
	}

}