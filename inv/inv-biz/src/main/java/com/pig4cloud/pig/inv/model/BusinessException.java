package com.pig4cloud.pig.inv.model;

/**
 * 业务异常：库存不足、SKU 不存在等场景统一抛出，
 * 由 GlobalExceptionHandler 转成 HTTP 409。
 */
public class BusinessException extends RuntimeException {

	public BusinessException(String message) {
		super(message);
	}

}