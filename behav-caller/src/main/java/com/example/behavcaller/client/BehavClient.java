package com.example.behavcaller.client;

import java.util.List;

import com.example.behavcaller.model.BehaviorEvent;
import com.example.behavcaller.model.BehaviorProfile;
import com.example.behavcaller.model.RecordBehaviorRequest;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * behav-biz 的 Feign 客户端。
 * <p>
 * 不写 url：启动时通过 Nacos 服务发现把 "behav-biz" 解析成实例地址， 再直连调用。
 */
@FeignClient(name = "behav-biz", contextId = "behavClient")
public interface BehavClient {

	@PostMapping("/behav/events")
	BehaviorEvent record(@RequestBody RecordBehaviorRequest request);

	@GetMapping("/behav/events")
	List<BehaviorEvent> list(@RequestParam(value = "userId", required = false) String userId);

	@GetMapping("/behav/profiles/{userId}")
	BehaviorProfile profile(@PathVariable("userId") String userId);

	@GetMapping("/behav/health")
	String health();

}
