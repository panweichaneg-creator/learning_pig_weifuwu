package com.pig4cloud.pig.behav.client;

import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.feign.annotation.NoToken;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(
		contextId = "remoteTradingPaymentService",
		name = "remoteTradingPaymentService",
		url = "${pay-biz.url:http://127.0.0.1:7010}")
public interface RemoteTradingPaymentService {

	@NoToken
	@PostMapping("/payment")
	R<Map<String, Object>> create(@RequestBody Map<String, Object> request);

	@NoToken
	@GetMapping("/payment/{id}")
	R<Map<String, Object>> get(@PathVariable("id") Long id);

	@NoToken
	@PostMapping("/payment/{id}/pay")
	R<Map<String, Object>> pay(@PathVariable("id") Long id);

	@NoToken
	@PostMapping("/payment/{id}/mock-success")
	R<Map<String, Object>> mockSuccess(@PathVariable("id") Long id);

}
