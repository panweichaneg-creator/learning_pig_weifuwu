package com.pig4cloud.pig.product.caller.feign;

import com.pig4cloud.pig.common.core.util.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(contextId = "remoteTradingOrderQueryService", value = "product-biz")
public interface RemoteOrderQueryService {

	@GetMapping("/order/{id}")
	R<Map<String, Object>> getOrder(@PathVariable("id") Long id);

	@GetMapping("/order/summary")
	R<Map<String, Object>> getOrderSummary();

}
