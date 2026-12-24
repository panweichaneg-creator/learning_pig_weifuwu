package com.pig4cloud.pig.order.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Feign 连通性演示接口：验证 ORDER → MEMBER 的调用链路，MEMBER 不可达时返回降级说明。 */
@RestController
@RequestMapping("/demo")
@Tag(name = "MEMBER 联调演示", description = "通过 Feign 查询 MEMBER 会员档案（连通性验证）")
public class RemoteMemberTestController {

	private final com.pig4cloud.pig.order.service.OrderService orderService;

	public RemoteMemberTestController(com.pig4cloud.pig.order.service.OrderService orderService) {
		this.orderService = orderService;
	}

	@GetMapping("/remote-member/{userId}")
	@Operation(summary = "Feign 调用 MEMBER GET /member/profiles?userId=（连通性验证）")
	public Map<String, Object> remoteMember(@PathVariable long userId) {
		return orderService.fetchRemoteMemberProfile(userId);
	}

}