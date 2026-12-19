package com.example.behavcaller.controller;

import java.util.List;

import com.example.behavcaller.client.BehavClient;
import com.example.behavcaller.model.BehaviorEvent;
import com.example.behavcaller.model.BehaviorProfile;
import com.example.behavcaller.model.RecordBehaviorRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/caller/behav")
@Tag(name = "behav 调用示例", description = "通过 Nacos 服务发现 + OpenFeign 调用 behav-biz")
public class BehavCallerController {

	private final BehavClient behavClient;

	public BehavCallerController(BehavClient behavClient) {
		this.behavClient = behavClient;
	}

	@PostMapping("/events")
	@Operation(summary = "记录用户行为", description = "Feign -> POST /behav/events")
	public BehaviorEvent record(@Valid @RequestBody RecordBehaviorRequest request) {
		return behavClient.record(request);
	}

	@GetMapping("/events")
	@Operation(summary = "查询用户行为", description = "Feign -> GET /behav/events")
	public List<BehaviorEvent> list(
			@Parameter(description = "用户 ID，不传则查询全部") @RequestParam(required = false) String userId) {
		return behavClient.list(userId);
	}

	@GetMapping("/profiles/{userId}")
	@Operation(summary = "查询用户行为画像", description = "Feign -> GET /behav/profiles/{userId}")
	public BehaviorProfile profile(@PathVariable("userId") String userId) {
		return behavClient.profile(userId);
	}

	@GetMapping("/health")
	@Operation(summary = "检查 behav-biz 是否可用", description = "Feign -> GET /behav/health，成功返回 ok")
	public String health() {
		return behavClient.health();
	}

}
