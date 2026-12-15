package com.pig4cloud.pig.product.controller;

import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.security.annotation.Inner;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Inner(value = false)
@RestController
@Tag(name = "Product health check", description = "Basic endpoint for service registration and routing checks")
public class DemoController {

	@Operation(summary = "Hello World")
	@GetMapping("/hello")
	public R<String> hello() {
		log.info("Product service health endpoint invoked");
		return R.ok("hello world");
	}
}
