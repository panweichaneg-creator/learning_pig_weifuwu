package com.pig4cloud.pig.product.caller.controller;

import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.product.caller.feign.RemoteMemberQueryService;
import com.pig4cloud.pig.product.caller.feign.RemoteOrderQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/demo/trading")
@RequiredArgsConstructor
public class TradingCallerController {

	private final RemoteOrderQueryService orderQueryService;

	private final RemoteMemberQueryService memberQueryService;

	@GetMapping("/order/{id}")
	public R<Map<String, Object>> getOrder(@PathVariable Long id) {
		return orderQueryService.getOrder(id);
	}

	@GetMapping("/order-summary")
	public R<Map<String, Object>> getOrderSummary() {
		return orderQueryService.getOrderSummary();
	}

	@GetMapping("/member-levels")
	public R<Map<String, Object>> getMemberLevels() {
		return memberQueryService.getMemberLevels();
	}

}
