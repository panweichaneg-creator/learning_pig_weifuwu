package com.pig4cloud.pig.member.service;

/** 业务异常：参数校验失败、状态非法流转等，HTTP 层映射为 400。 */
public class BusinessException extends RuntimeException {

	public BusinessException(String message) {
		super(message);
	}

}