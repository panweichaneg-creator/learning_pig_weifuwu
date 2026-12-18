package com.pig4cloud.pig.behav.api;

import com.pig4cloud.pig.behav.model.BehaviorEvent;
import com.pig4cloud.pig.behav.model.BehaviorProfile;
import com.pig4cloud.pig.behav.model.RecordBehaviorRequest;
import com.pig4cloud.pig.behav.service.BehaviorService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/behav")
@Tag(name = "用户行为", description = "行为采集、事件查询和简单画像统计")
public class BehaviorController {

	private final BehaviorService behaviorService;

	public BehaviorController(BehaviorService behaviorService) {
		this.behaviorService = behaviorService;
	}

	@PostMapping("/events")
	@Operation(summary = "记录用户行为")
	public BehaviorEvent record(@Valid @RequestBody RecordBehaviorRequest request) {
		return behaviorService.record(request);
	}

	@GetMapping("/events")
	@Operation(summary = "查询用户行为")
	public List<BehaviorEvent> list(@RequestParam(required = false) String userId) {
		return behaviorService.list(userId);
	}

	@GetMapping("/profiles/{userId}")
	@Operation(summary = "查询用户行为画像")
	public BehaviorProfile profile(@PathVariable String userId) {
		return behaviorService.profile(userId);
	}

	@GetMapping("/health")
	@Operation(summary = "健康检查")
	public String health() {
		return "ok";
	}
}
