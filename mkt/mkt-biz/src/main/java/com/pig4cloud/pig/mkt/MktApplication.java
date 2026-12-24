package com.pig4cloud.pig.mkt;

import com.pig4cloud.pig.common.feign.annotation.EnablePigFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@EnablePigFeignClients
public class MktApplication {

	public static void main(String[] args) {
		SpringApplication.run(MktApplication.class, args);
	}
}