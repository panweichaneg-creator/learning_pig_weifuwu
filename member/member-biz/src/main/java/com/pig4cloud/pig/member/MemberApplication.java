package com.pig4cloud.pig.member;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MEMBER 会员管理服务启动类（组员C）。纯内存存储，无外部服务依赖。
 */
@SpringBootApplication
public class MemberApplication {

	public static void main(String[] args) {
		SpringApplication.run(MemberApplication.class, args);
	}

}