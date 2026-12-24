package com.pig4cloud.pig.inv.api;

import com.pig4cloud.pig.inv.model.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/** 业务异常统一转 HTTP 409（冲突），便于前端区分参数错误与库存冲突。 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(BusinessException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public Map<String, Object> handleBusiness(BusinessException e) {
		return Map.of("error", e.getMessage());
	}

}