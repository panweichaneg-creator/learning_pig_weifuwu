package com.pig4cloud.pig.product.caller.feign;

import com.pig4cloud.pig.common.core.util.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@FeignClient(contextId = "remoteTradingMemberQueryService", value = "product-biz")
public interface RemoteMemberQueryService {

	@GetMapping("/member/levels")
	R<Map<String, Object>> getMemberLevels();

}
