package com.pig4cloud.pig.sys;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SYS 用户管理服务启动类（组员A）。
 * 课程演示版：纯内存存储、简单 Token鉴权，不接 MySQL/Nacos。
 */
@SpringBootApplication
public class SysApplication {

	public static void main(String[] args) {
		SpringApplication.run(SysApplication.class, args);
	}

}