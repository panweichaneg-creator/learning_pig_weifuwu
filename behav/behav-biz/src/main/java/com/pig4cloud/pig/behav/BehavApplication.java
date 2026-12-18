package com.pig4cloud.pig.behav;

import com.pig4cloud.pig.common.feign.annotation.EnablePigFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@EnablePigFeignClients
public class BehavApplication {

	public static void main(String[] args) {
		SpringApplication.run(BehavApplication.class, args);
	}
}
