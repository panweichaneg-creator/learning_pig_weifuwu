package com.pig4cloud.pig.order.api;

import com.pig4cloud.pig.order.service.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/** 业务异常统一映射为 400 + JSON 错误体，便于前端/联调排错。 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(BusinessException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	@ResponseBody
	public Map<String, Object> handleBusiness(BusinessException ex) {
		return Map.of("code", 400, "message", ex.getMessage());
	}

}