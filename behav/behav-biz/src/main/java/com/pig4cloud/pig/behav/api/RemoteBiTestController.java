package com.pig4cloud.pig.behav.api;

import com.pig4cloud.pig.behav.client.RemoteBiQueryService;
import com.pig4cloud.pig.common.core.util.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/demo")
@Tag(name = "BI 联调", description = "通过 Nacos 和 Feign 验证 BEHAV 到 BI 的服务调用")
public class RemoteBiTestController {

	private final RemoteBiQueryService remoteBiQueryService;

	public RemoteBiTestController(RemoteBiQueryService remoteBiQueryService) {
		this.remoteBiQueryService = remoteBiQueryService;
	}

	@GetMapping("/remote-bi-test")
	@Operation(summary = "验证 BI 服务连通性")
	public R<String> test(@RequestParam(defaultValue = "hello") String keyword) {
		return remoteBiQueryService.test(keyword);
	}

	@GetMapping("/remote-bi-kpi")
	@Operation(summary = "查询 BI KPI")
	public R<Map<String, Object>> kpi() {
		return remoteBiQueryService.kpi();
	}
}
