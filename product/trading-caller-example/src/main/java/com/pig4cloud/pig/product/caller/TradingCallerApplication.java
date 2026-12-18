package com.pig4cloud.pig.product.caller;

import com.pig4cloud.pig.common.feign.annotation.EnablePigFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnablePigFeignClients
@EnableDiscoveryClient
@SpringBootApplication
public class TradingCallerApplication {

	public static void main(String[] args) {
		SpringApplication.run(TradingCallerApplication.class, args);
	}

}
