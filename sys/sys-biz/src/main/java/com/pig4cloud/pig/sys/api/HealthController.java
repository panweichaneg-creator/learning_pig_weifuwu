package com.pig4cloud.pig.sys.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 健康检查接口，TokenInterceptor 放行。 */
@RestController
@Tag(name = "SYS 健康检查")
public class HealthController {

	@GetMapping("/sys/health")
	@Operation(summary = "健康检查")
	public String health() {
		return "ok";
	}

}