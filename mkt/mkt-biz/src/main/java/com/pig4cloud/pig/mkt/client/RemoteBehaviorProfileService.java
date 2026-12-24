package com.pig4cloud.pig.mkt.client;

import com.pig4cloud.pig.common.feign.annotation.NoToken;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * BEHAV 用户行为服务客户端：查询用户画像，用于营销活动定向投放。
 * url 为空时通过 Nacos 服务名 behav-biz 发现；配置了 behav-biz.url 则直连。
 */
@FeignClient(contextId = "remoteBehaviorProfileService", name = "behav-biz", url = "${behav-biz.url:}")
public interface RemoteBehaviorProfileService {

	/**
	 * BEHAV 画像接口返回裸 JSON（非 R<T> 包装），字段与 behav-biz 的 BehaviorProfile 一致：
	 * userId / eventCount / eventCounts。
	 */
	@NoToken
	@GetMapping("/behav/profiles/{userId}")
	Map<String, Object> profile(@PathVariable("userId") String userId);

}