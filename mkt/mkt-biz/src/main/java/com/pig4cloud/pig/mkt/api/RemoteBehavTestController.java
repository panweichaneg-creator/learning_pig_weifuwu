package com.pig4cloud.pig.mkt.api;

import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.mkt.client.RemoteBehaviorProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/demo")
@Tag(name = "BEHAV 联调", description = "通过 Nacos 和 Feign 验证 MKT 到 BEHAV 的用户画像查询链路")
public class RemoteBehavTestController {

	private final RemoteBehaviorProfileService behaviorProfileService;

	public RemoteBehavTestController(RemoteBehaviorProfileService behaviorProfileService) {
		this.behaviorProfileService = behaviorProfileService;
	}

	@GetMapping("/remote-behav-profile/{userId}")
	@Operation(summary = "查询 BEHAV 用户画像（服务发现直连）")
	public R<Map<String, Object>> profile(@PathVariable String userId) {
		return R.ok(behaviorProfileService.profile(userId));
	}

}