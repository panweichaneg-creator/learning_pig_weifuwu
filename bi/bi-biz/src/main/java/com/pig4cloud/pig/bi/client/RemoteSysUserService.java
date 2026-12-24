package com.pig4cloud.pig.bi.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * SYS 用户服务客户端（连通性演示）：url 为空时按服务名 sys-biz 走负载均衡，
 * 配置了 sys-biz.url（如 http://127.0.0.1:8040）则直连。
 */
@FeignClient(contextId = "remoteSysUserService", name = "sys-biz", url = "${sys-biz.url:}")
public interface RemoteSysUserService {

	/** SYS 用户接口返回裸 JSON（字段与 sys-biz 的 User 一致）。 */
	@GetMapping("/sys/users/{id}")
	Map<String, Object> getUser(@PathVariable("id") long id);

}