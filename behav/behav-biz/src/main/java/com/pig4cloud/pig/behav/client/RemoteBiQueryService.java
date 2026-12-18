package com.pig4cloud.pig.behav.client;

import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.feign.annotation.NoToken;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(contextId = "remoteBiQueryService", value = "bi-biz")
public interface RemoteBiQueryService {

	@NoToken
	@GetMapping("/query/test")
	R<String> test(@RequestParam("keyword") String keyword);

	@NoToken
	@GetMapping("/query/kpi")
	R<Map<String, Object>> kpi();
}
