package com.pig4cloud.pig.prod.model;

/**
 * 业务异常：状态机非法流转、名称重复、参数不合法等场景统一抛出，
 * 由 GlobalExceptionHandler 转成 HTTP 400/409。
 */
public class BusinessException extends RuntimeException {

	public BusinessException(String message) {
		super(message);
	}

}