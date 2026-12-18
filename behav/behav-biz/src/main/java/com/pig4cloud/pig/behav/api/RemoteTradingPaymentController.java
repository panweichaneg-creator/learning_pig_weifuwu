package com.pig4cloud.pig.behav.api;

import com.pig4cloud.pig.behav.client.RemoteTradingPaymentService;
import com.pig4cloud.pig.common.core.util.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/demo/remote-payment")
@Tag(name = "商品交易支付联调", description = "通过 HTTP 显式地址调用 pay-biz 支付测试接口")
public class RemoteTradingPaymentController {

	private final RemoteTradingPaymentService remoteTradingPaymentService;

	public RemoteTradingPaymentController(RemoteTradingPaymentService remoteTradingPaymentService) {
		this.remoteTradingPaymentService = remoteTradingPaymentService;
	}

	@PostMapping
	@Operation(summary = "创建支付单")
	public R<Map<String, Object>> create(@RequestBody Map<String, Object> request) {
		return remoteTradingPaymentService.create(request);
	}

	@GetMapping("/{id}")
	@Operation(summary = "查询支付单")
	public R<Map<String, Object>> get(@PathVariable Long id) {
		return remoteTradingPaymentService.get(id);
	}

	@PostMapping("/{id}/pay")
	@Operation(summary = "发起模拟支付")
	public R<Map<String, Object>> pay(@PathVariable Long id) {
		return remoteTradingPaymentService.pay(id);
	}

	@PostMapping("/{id}/mock-success")
	@Operation(summary = "演示支付成功")
	public R<Map<String, Object>> mockSuccess(@PathVariable Long id) {
		return remoteTradingPaymentService.mockSuccess(id);
	}

}
